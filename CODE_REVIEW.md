# OOP / Semantics Review — venmo_backend

## Context

This is a review of whether the codebase (a Spring Boot ledger/wallet backend, package `com.timmy.payments_wallets`) follows proper Java OOP principles and semantics, with a concrete list of changes to bring it to a proper state. This is a learning project modeling Venmo-style money movement (double-entry ledger + wallet balances), so correctness around money and object design quality both matter.

The review covered all 39 source files across `entities/`, `enums/`, `repositories/`, `services/`, `controllers/`, `daos/`, `exceptions/`, and `config/`, plus `application.properties`. Findings below are grouped by theme, in priority order, each with the concrete problem and the fix.

The core pattern running through the codebase: **entities are anemic Lombok `@Data` bags with zero behavior, and every invariant that should live on the domain model instead lives (inconsistently) in services — or nowhere at all.** That single root cause explains most of the correctness and OOP-design findings below.

---

## Priority 0 — Live bugs / security exposure (fix regardless of anything else)

1. ✅ DONE **`LedgerAccountService` has a null repository — live NPE bug**
   `services/LedgerAccountService.java:13`: `priva≈te LedgerAccountRepository ledgerAccountRepo;` has no `@RequiredArgsConstructor`, no Lombok constructor annotation, no `@Autowired`, and no explicit constructor at all. Spring will only find the implicit default no-arg constructor, so `ledgerAccountRepo` is never injected — every method (`getPlatformCashAccount`, `getUserAccount`, `getPaystackProcessingFeeAccount`) NPEs at runtime the moment it's called (i.e., the first time anyone funds a wallet or transfers funds).
   **Fix:** make the field `private final LedgerAccountRepository ledgerAccountRepo;` and add `@RequiredArgsConstructor`, matching the pattern already used in `AuthenticationService`/`WalletController`.

2. **Hardcoded secrets committed to `application.properties`**
   `jwt.secret=kFkW9W9Wx9zbcnAzMI4NGyYRfCgc5Fzj` and `spring.datasource.password=password` are plaintext in source. Anyone with repo access can forge JWTs for any user.
   **Fix:** externalize via env vars (`jwt.secret=${JWT_SECRET}`, `spring.datasource.password=${DB_PASSWORD}`), rotate the leaked key, and split dev/prod profiles so `ddl-auto=create-drop` and `show-sql=true` never run against a real database.

3. ✅ DONE **`FundWalletRequest` allows negative amounts, silently draining a wallet**
   `POST /api/wallets/fund` with `{"amount": -1000}` passes validation (only `@NotNull` on `amount`) and is added directly to the balance, decreasing it with no floor — unlike `transferFunds`, which does check for a positive amount.
   **Fix:** add `@Positive` to `FundWalletRequest.amount`, and defensively re-check in `WalletService.fundWallet` (never trust DTO validation alone for money-moving code).

4. **Repository generic ID types don't match entity ID types**
   `LedgerAccountRepository extends JpaRepository<LedgerAccount, Long>`, and likewise `LedgerTransactionRepository`/`LedgerEntryRepository` declare `Long`, but all three entities use `@Id @GeneratedValue(strategy = GenerationType.UUID) private String id`. `findById`/`deleteById` are effectively unusable as typed.
   **Fix:** change all three to `JpaRepository<Entity, String>`.

---

## Priority 1 — Money-safety / transactional integrity

This is a double-entry ledger; these are the most consequential fixes for correctness.

5. **No `@Transactional` anywhere in the codebase.** Every money-moving flow is multiple independent saves:
   - `WalletService.transferFunds`: saves both wallets, then separately calls `ledgerService.transferFundsLedger(...)`, which itself does more independent saves. A crash mid-sequence leaves wallets and ledger out of sync — real money silently vanishes or duplicates.
   - `LedgerEntryService.createFundWalletEntries`: three independent `save()` calls (platform cash, Paystack fee, user credit) with no atomicity — a partial write breaks the double-entry invariant (debits ≠ credits).
   - `AuthenticationService.signup`: saves `User` then `Wallet` non-atomically — a failure between the two produces an orphaned user with no wallet.
   **Fix:** add `@Transactional` at the top-level orchestrating methods (`WalletService.fundWallet`, `WalletService.transferFunds`, `AuthenticationService.signup`) so the whole call chain (wallet update → ledger transaction → ledger entries) commits or rolls back as one unit. Default `REQUIRED` propagation handles the nested calls automatically once the boundary methods are annotated.

6. **No concurrency control on wallet balance — lost-update race condition.**
   Two concurrent transfers/fundings on the same wallet read the same starting balance; one update is lost, or a transfer can overdraw a wallet since the balance-check and the debit aren't atomic relative to other in-flight transactions.
   **Fix:** add `@Version` (optimistic locking) to `Wallet`, or a pessimistic-lock repository method (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) used inside the now-`@Transactional` methods. Handle the resulting `OptimisticLockException`/`PessimisticLockException` with a clear retry or error response.

7. **Get-or-create race in `LedgerAccountService`.**
   Two concurrent first-time fundings for the same user can both miss the lookup (`findByName(...).orElse(null)` then conditionally `save`) and create duplicate `LedgerAccount` rows, fragmenting that user's ledger balance. Compounded by finding #9 below (uniqueness isn't actually enforced at the DB level).
   **Fix:** enforce a real DB unique constraint on `LedgerAccount.name` (see #9) and wrap creation in `@Transactional`, catching `DataIntegrityViolationException` to re-fetch on race — or better, provision the well-known accounts (`PLATFORM_CASH`, `PAYSTACK_PROCESSING_FEE`) once at startup instead of lazily per-request.

---

## Priority 2 — Domain model correctness (the core OOP issue)

8. **`@Data` on every JPA entity** (`LedgerAccount`, `LedgerEntry`, `LedgerTransaction`, `User`, `Wallet`) generates `equals()`/`hashCode()`/`toString()` over *all* fields, including lazy-loaded associations. This causes:
   - `LazyInitializationException` or full N+1 loads whenever `toString()`/`equals()` fires (e.g., in a log statement, a collection, or a debugger).
   - Bidirectional cycles (`LedgerAccount.entries` ↔ `LedgerEntry.account`) risking `StackOverflowError`.
   - Broken entity identity semantics: `equals`/`hashCode` should be based on `id` alone, not mutable business fields — otherwise two representations of the same row can compare unequal, and hashCode changes as fields mutate (breaks `HashSet`/`HashMap` usage).
   - **`User.toString()` will print the password in plaintext** — a credential-leak risk anywhere a `User` is logged.
   **Fix:** replace `@Data` with `@Getter` (+ `@Setter` only where genuinely needed) plus a hand-written `equals`/`hashCode` keyed on `id`, and a manual `toString()` that excludes lazy associations and sensitive fields (`password`).

9. **`Wallet.balance` is mutated through a public Lombok setter with zero invariant enforcement.**
   Nothing on the entity itself prevents `wallet.setBalance(-500)`; correctness depends entirely on service-layer discipline (a leaky/anemic abstraction).
   **Fix:** remove the public setter; add `credit(BigDecimal amount)` / `debit(BigDecimal amount)` methods on `Wallet` that validate positivity and non-negative resulting balance, throwing a domain exception (`InsufficientFundsException`) otherwise. Update `WalletService` to call these instead of `getBalance().add(...)` + `setBalance(...)`.

10. **`@Unique` on `LedgerAccount.name` is the wrong annotation** — it's `org.checkerframework.common.aliasing.qual.Unique`, a Checker Framework aliasing annotation with no effect on schema generation or runtime validation. `LedgerAccountService`'s get-or-create logic (#7) silently depends on uniqueness that isn't actually enforced.
    **Fix:** replace with `@Column(nullable = false, unique = true)` plus `@NotBlank`.

11. **`cascade = CascadeType.ALL` on `LedgerAccount.entries` and `LedgerTransaction.entries`** — deleting an account or transaction would cascade-delete ledger entries, destroying the append-only audit trail a ledger is supposed to guarantee.
    **Fix:** drop the cascade (or restrict to `PERSIST`); ledger entries should never be deleted via their parent.

12. **No `LedgerEntry.amount` validation** — no `@NotNull`, no positivity constraint, no `@Digits`/precision-scale. Nothing stops a negative or null amount from being persisted, silently corrupting the ledger.
    **Fix:** `@NotNull @DecimalMin(value = "0.00", inclusive = false)` plus `@Column(precision = 19, scale = 4)` (apply the same precision/scale fix to `Wallet.balance`).

13. **No double-entry balance invariant anywhere** — nothing asserts sum(debits) == sum(credits) before a `LedgerTransaction`'s entries are persisted; correctness is "correct by convention" across `LedgerService`/`LedgerEntryService`/`LedgerAccountService`, not structurally guaranteed.
    **Fix:** introduce a small value object/domain method (e.g. `LedgerTransaction.postDoubleEntry(...)` or a `LedgerPosting` builder) that validates balance before allowing persistence.

14. **Behavior-free enums** — `LedgerAccountNormality` (DEBIT/CREDIT) is pure data even though "does a debit increase or decrease this account" is core bookkeeping logic that's a natural fit for the enum itself.
    **Fix:** add `signFor(...)`/`appliesTo(...)`-style methods to `LedgerAccountNormality` to remove ad-hoc sign logic from services.

15. **Dead/unclear code:** `LedgerAccountType` enum is never referenced by the `LedgerAccount` entity (which uses `LedgerAccountCategory`/`LedgerAccountNormality` instead), and `LedgerAccountService.getAccountName()` duplicates logic already inlined in `getUserAccount()` and is unused.
    **Fix:** wire `LedgerAccountType` into `LedgerAccount` or delete it; delete `getAccountName()` or consolidate the duplicated name-building logic into one place.

16. **`User implements UserDetails` directly on the JPA entity** — mixes persistence with the Spring Security contract, and leaks the entity type into `WalletController` via `@AuthenticationPrincipal User`. Also `User.getAuthorities()` NPEs if `role` is null (no null-guard, no `@Column(nullable=false)`).
    **Fix:** introduce `UserPrincipal implements UserDetails` wrapping `User` (id/email/authorities only), used everywhere `UserDetails` is needed instead of the entity itself; add `@Column(nullable = false)` to `role`.

---

## Priority 3 — Service-layer design (SRP, DI, exceptions)

17. **No interfaces for any service** — `WalletService`, `LedgerService`, `LedgerEntryService`, `LedgerAccountService`, `UserService`, `AuthenticationService` are all concrete classes injected directly into each other and into controllers. This violates Dependency Inversion and forces class-mocking in tests instead of clean interface mocks.
    **Fix:** at minimum, add interfaces at the service boundaries controllers depend on (`WalletOperations`, etc.) with `*Impl` implementations.

18. **Generic exceptions instead of a domain exception hierarchy** — `IllegalStateException("wallet not found")`, `IllegalArgumentException("You cannot transfer to yourself")`, etc., are used throughout `WalletService`, `AuthenticationService` (mixes in framework's `UsernameNotFoundException` too). Only one custom exception (`EmailAlreadyInUseException`) exists in the whole codebase.
    **Fix:** introduce `WalletNotFoundException`, `InsufficientFundsException`, `SelfTransferException`, etc., extending a common `DomainException`, each mapped to a precise HTTP status in `GlobalExceptionHandler`.

19. **`GlobalExceptionHandler` status-code issues:** `AuthenticationException` maps to `400 BAD_REQUEST` instead of `401 UNAUTHORIZED`; `IllegalStateException` maps to `404 NOT_FOUND` with no semantic justification (any accidental `IllegalStateException` elsewhere silently becomes a 404); there is no catch-all `@ExceptionHandler(Exception.class)`, so unexpected exceptions bypass the API's consistent error contract entirely.
    **Fix:** correct the status codes, replace the generic-exception mappings with the domain hierarchy from #18, and add a final catch-all handler that logs server-side and returns a generic 500.

20. **Magic values:** `LedgerEntryService` hardcodes the Paystack fee rate (`amount.multiply(new BigDecimal("0.015"))`); `LedgerService` builds a "transaction ID" via `new Date().toString()` — not unique under concurrency, not a real identifier.
    **Fix:** move the fee rate to `@ConfigurationProperties` (e.g. `paystack.processing-fee-rate`); replace the date-string ID with `UUID.randomUUID().toString()` or drop the redundant field in favor of the entity's own generated `id`.

21. **Inconsistent DI style** — `LedgerEntryService`/`LedgerService` use `@NoArgsConstructor` + `@AllArgsConstructor` on non-final fields instead of `@RequiredArgsConstructor` + `final`, unlike `AuthenticationService`. `UserController` similarly uses `@AllArgsConstructor` on a non-final field, unlike `AuthController`/`WalletController`.
    **Fix:** standardize on `@RequiredArgsConstructor` + `private final` fields everywhere for real immutability guarantees on collaborators.

22. **`UserController.getUsers()` has no access control or pagination** — any authenticated user can enumerate the full user list.
    **Fix:** add `@PreAuthorize` (role-appropriate) and `Pageable` support.

---

## Priority 4 — DTO design and minor config issues

23. ✅ DONE **DTOs are mutable `@Data` classes instead of immutable records** — `LoginRequest`/`SignupRequest` in particular generate a `toString()` that includes `password` in plaintext (credential-leak-in-logs risk, same as #8).
    **Fix:** convert request/response DTOs to Java `record`s with validation annotations on the components; this also removes the setter surface entirely.

24. ✅ DONE **Validation gaps:** `SignupRequest.email` has only `@NotBlank`, missing `@Email` (inconsistent with `LoginRequest` and the `User` entity's own constraint); `TransferFundsRequest.userId` uses `@NotNull` instead of `@NotBlank` (permits `""`).
    **Fix:** add `@Email` to `SignupRequest.email`; switch `@NotNull` → `@NotBlank` for string identifiers.

25. **`WalletResponse.balance` is typed `String`** (built via `wallet.getBalance().toString()`), discarding numeric type safety at the API boundary.
    **Fix:** keep `balance` as `BigDecimal` in the DTO; let Jackson serialize it directly.

26. ✅ DONE **`.httpBasic(Customizer.withDefaults())` enabled alongside stateless JWT auth** in `SecurityConfiguration` — inconsistent with a token-based, `SessionCreationPolicy.STATELESS` design and unnecessarily widens the auth surface.
    **Fix:** remove `.httpBasic(...)`.

27. **`JwtService` hardcodes the 24h token expiration inline** and recomputes the `SecretKey` from the raw string on every call instead of building it once.
    **Fix:** externalize expiration via `@Value("${jwt.expiration-ms}")`; build the `SecretKey` once (e.g. in a `@PostConstruct` or a field initializer).

28. ✅ DONE **Mutable `java.util.Date` fields for timestamps** across all entities, manually defaulted (`new Date()`) rather than using JPA auditing.
    **Fix:** switch to `Instant` with `@CreationTimestamp`/`@UpdateTimestamp` (or Spring Data JPA auditing), and make `createdAt` non-updatable.

---

## Addendum (2026-08-29): `POST /api/wallets/withdraw`

A new withdrawal endpoint was added (`WalletController.withdrawFunds` → `WalletService.withdrawFunds`, reusing `FundWalletRequest` as its body). Reviewed against the same standards as the rest of the wallet flows.

29. **Withdrawals never touch the ledger — breaks the double-entry invariant outright.** `fundWallet` and `transferFunds` both call into `ledgerService` to post matching entries after moving money; `withdrawFunds` mutates `wallet.balance` directly and never calls the ledger at all. From the first withdrawal onward, the wallet balance and the sum of that user's ledger entries will diverge — the core accounting guarantee this system exists to provide is violated by this one endpoint.
    **Fix:** add `LedgerTransactionType.WALLET_WITHDRAWAL` to the enum (currently only `FUNDS_TRANSFER`/`WALLET_FUNDING` exist), add a `LedgerService.withdrawFundsLedger(userId, amount)` + `LedgerEntryService.createWithdrawFundsEntries(...)` that post the mirror image of `fundWallet`'s entries (debit the user's wallet liability account, credit platform cash), and call it from `WalletService.withdrawFunds` the same way `fundWallet` calls `fundWalletLedger`.

30. **No `@Transactional`, no concurrency control** — the same class of issue as items #5/#6 above, now present in a third money-moving method. Once the ledger call from #29 is added, a crash between the balance save and the ledger write desyncs the two; concurrent withdrawals against the same wallet can also overdraw it via the same lost-update race already flagged for `fundWallet`/`transferFunds`.
    **Fix:** same as #5/#6 — wrap in `@Transactional`; add `@Version` (or pessimistic locking) to the balance read.

31. **Validation runs after the value it should gate is already computed, and the two checks are in the wrong order.** In `withdrawFunds`, `newBalance` is computed via `wallet.getBalance().subtract(amount)` *before* either the insufficient-funds check or the positive-amount check. `@Positive` on `FundWalletRequest.amount` currently prevents a bad amount from reaching this code via the HTTP endpoint, but the method itself has no defense if ever called from elsewhere (e.g. an internal/batch caller) without DTO validation, and the check order (balance-sufficiency before positivity) reads backwards.
    **Fix:** validate positivity, then balance-sufficiency, and only then compute `newBalance` — mirroring the order `transferFunds` already uses correctly.

32. **Reuses `FundWalletRequest` as the withdrawal request body.** Semantically confusing (a "fund wallet" request type doubling as the withdrawal contract) and inconsistent with the codebase's own convention of one DTO per operation (`TransferFundsRequest` exists as its own type). It also couples the two operations: a field added to serve one (e.g. a payment-method reference on `FundWalletRequest`) leaks into the other's contract for free.
    **Fix:** add a dedicated `WithdrawFundsRequest` DTO — same shape today (`@NotNull @Positive BigDecimal amount`) but decoupled from `FundWalletRequest`.

33. **Adjacent bug spotted in the same diff:** `fundWallet`'s new positive-amount guard uses `if (amount.compareTo(BigDecimal.ZERO) < 0)`, which rejects negative amounts but **allows zero** — contradicting its own error message ("Amount must be greater than zero"). `transferFunds` and `withdrawFunds` both correctly use `<= 0`.
    **Fix:** change `fundWallet`'s check to `<= 0` for consistency with the other two methods and the stated message.

---

## Suggested implementation order

Given the dependencies between these fixes, doing them in roughly this order avoids rework:

1. **P0 items (1–4)** — the DI bug and hardcoded secrets are correctness/security blockers independent of everything else; fix immediately.
2. **Domain model pass (8–16)** — fix entities first (`@Data` → `@Getter`+manual equals/hashCode, `Wallet.credit/debit`, `LedgerEntry` validation, cascade/unique fixes) since services will be rewritten to call the new entity methods.
3. **Transactional/concurrency pass (5–7)** — add `@Transactional` and locking once the entity methods they'll call are stable.
4. **Service-layer cleanup (17–22)** — exception hierarchy, DI consistency, magic-value extraction, interfaces.
5. **DTO/config polish (23–28)** — lowest risk, can be done last or in parallel by a separate pass.

## Verification

- After each pass, run `./mvnw test` (or `./gradlew test`, whichever wrapper is present) and the existing `PaymentsWalletsApplicationTests` context-load test to catch wiring breaks early (this would have caught the `LedgerAccountService` DI bug).
- For the transactional/concurrency fixes, add a test that fires concurrent `transferFunds`/`fundWallet` calls against the same wallet and asserts the final balance is correct (no lost updates) and no ledger entries are orphaned.
- For entity `equals`/`hashCode` changes, add a unit test confirming two managed instances with the same `id` are equal and hash consistently, and that `toString()` never touches lazy associations or `password`.
- Manually exercise `POST /api/auth/signup`, `POST /api/wallets/fund`, `POST /api/wallets/transfer` via curl/Postman after the P0 fixes to confirm the app boots and the previously-broken `LedgerAccountService` path now works end-to-end.
