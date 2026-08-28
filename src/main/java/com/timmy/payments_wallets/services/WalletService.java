package com.timmy.payments_wallets.services;

import com.timmy.payments_wallets.daos.wallet.WalletResponse;
import com.timmy.payments_wallets.entities.LedgerAccount;
import com.timmy.payments_wallets.entities.LedgerEntry;
import com.timmy.payments_wallets.entities.LedgerTransaction;
import com.timmy.payments_wallets.entities.Wallet;
import com.timmy.payments_wallets.enums.LedgerAccountCategory;
import com.timmy.payments_wallets.enums.LedgerAccountNormality;
import com.timmy.payments_wallets.repositories.LedgerAccountRepository;
import com.timmy.payments_wallets.repositories.LedgerEntryRepository;
import com.timmy.payments_wallets.repositories.LedgerTransactionRepository;
import com.timmy.payments_wallets.repositories.WalletRepository;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class WalletService {
  private WalletRepository walletRepository;
  private LedgerAccountRepository ledgerAccountRepo;
  private LedgerTransactionRepository ledgerTransactionRepo;
  private LedgerEntryRepository ledgerEntryRepo;

  public WalletResponse getWalletByUserId(String userId) {
    Wallet wallet =
        walletRepository
            .findByUserId(userId)
            .orElseThrow(() -> new IllegalStateException("wallet not found"));

    return WalletResponse.builder().balance(wallet.getBalance().toString()).build();
  }

  public WalletResponse fundWallet(String userId, BigDecimal amount) {
    Wallet wallet =
        walletRepository
            .findByUserId(userId)
            .orElseThrow(() -> new IllegalStateException("wallet not found"));

    var newBalance = wallet.getBalance().add(amount);

    wallet.setBalance(newBalance);
    walletRepository.save(wallet);

    // Ledger reconciliation
    // ACCOUNTS
    var userWalletName = String.format("user_%s_wallet", userId);
    var platformCashName = "platform_cash";
    var paystackProcessingFeeName = "paystack_processing_fee";

    var transactionType = "wallet_funding";

    BigDecimal paystackFeeAmount = amount.multiply(new BigDecimal("0.015"));
    BigDecimal platformCashAmount = amount.subtract(paystackFeeAmount);

    Optional<LedgerAccount> platformAccount;
    Optional<LedgerAccount> userAccount;
    Optional<LedgerAccount> paystackFeeAccount;

    String transactionId = new Date().toString();
    String transactionDescription =
        String.format("User with id %s, funded their wallet with amount: %s", userId, amount);

    platformAccount = ledgerAccountRepo.findByName(platformCashName);
    userAccount = ledgerAccountRepo.findByName(userWalletName);
    paystackFeeAccount = ledgerAccountRepo.findByName(paystackProcessingFeeName);

    if (platformAccount.isEmpty()) {
      LedgerAccount ledgerAccount =
          LedgerAccount.builder()
              .name(platformCashName)
              .category(LedgerAccountCategory.ASSET)
              .normality(LedgerAccountNormality.DEBIT)
              .build();

      ledgerAccountRepo.save(ledgerAccount);

      platformAccount = Optional.of(ledgerAccount);
    }

    if (userAccount.isEmpty()) {
      LedgerAccount ledgerAccount =
          LedgerAccount.builder()
              .name(userWalletName)
              .category(LedgerAccountCategory.LIABILITY)
              .normality(LedgerAccountNormality.CREDIT)
              .build();

      ledgerAccountRepo.save(ledgerAccount);

      userAccount = Optional.of(ledgerAccount);
    }

    if (paystackFeeAccount.isEmpty()) {
      LedgerAccount ledgerAccount =
          LedgerAccount.builder()
              .name(paystackProcessingFeeName)
              .category(LedgerAccountCategory.EXPENSE)
              .normality(LedgerAccountNormality.DEBIT)
              .build();

      ledgerAccountRepo.save(ledgerAccount);

      paystackFeeAccount = Optional.of(ledgerAccount);
    }

    // TRANSACTIONS
    LedgerTransaction ledgerTransaction =
        LedgerTransaction.builder()
            .description(transactionDescription)
            .transactionId(transactionId)
            .transaction_type(transactionType)
            .build();
    ledgerTransactionRepo.save(ledgerTransaction);

    //    ENTRIES
    LedgerEntry ledgerEntryForPlatformCash =
        LedgerEntry.builder()
            .transaction(ledgerTransaction)
            .account(platformAccount.orElse(null))
            .direction(LedgerAccountNormality.DEBIT)
            .amount(platformCashAmount)
            .build();

    ledgerEntryRepo.save(ledgerEntryForPlatformCash);

    LedgerEntry ledgerEntryForUser =
        LedgerEntry.builder()
            .transaction(ledgerTransaction)
            .account(userAccount.orElse(null))
            .direction(LedgerAccountNormality.CREDIT)
            .amount(amount)
            .build();

    ledgerEntryRepo.save(ledgerEntryForUser);

    LedgerEntry ledgerEntryForPaystack =
        LedgerEntry.builder()
            .transaction(ledgerTransaction)
            .account(paystackFeeAccount.orElse(null))
            .direction(LedgerAccountNormality.DEBIT)
            .amount(paystackFeeAmount)
            .build();

    ledgerEntryRepo.save(ledgerEntryForPaystack);

    return WalletResponse.builder().balance(newBalance.toString()).build();
  }

  public WalletResponse transferFunds(
      String ownerUserId, String transferToUserId, BigDecimal amount) {

    if (ownerUserId.equals(transferToUserId)) {
      throw new IllegalArgumentException("You cannot transfer to yourself");
    }

    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("Amount must be positive");
    }

    Wallet ownerWallet =
        walletRepository
            .findByUserId(ownerUserId)
            .orElseThrow(() -> new IllegalArgumentException("User wallet not found"));

    Wallet transferToWallet =
        walletRepository
            .findByUserId(transferToUserId)
            .orElseThrow(() -> new IllegalArgumentException("Transfer to wallet not found"));

    if (ownerWallet.getBalance().compareTo(amount) < 0) {
      throw new IllegalArgumentException("Amount cannot be greater than balance");
    }

    var newBalance = ownerWallet.getBalance().subtract(amount);

    transferToWallet.setBalance(transferToWallet.getBalance().add(amount));
    ownerWallet.setBalance(newBalance);

    walletRepository.save(ownerWallet);
    walletRepository.save(transferToWallet);


    // Ledger reconciliation
    // ACCOUNTS
    var userWalletName = String.format("user_%s_wallet", ownerUserId);
    var transferToUserWalletName = String.format("user_%s_wallet", ownerUserId);

    var transactionType = "fund_transfer";

    Optional<LedgerAccount> userAccount;
    Optional<LedgerAccount> transferToUserAccount;

    String transactionId = new Date().toString();
    String transactionDescription =
            String.format("User with id %s, transferred amount: %s to user with id %s", ownerUserId, amount,  transferToUserId);

    userAccount = ledgerAccountRepo.findByName(userWalletName);
    transferToUserAccount = ledgerAccountRepo.findByName(transferToUserWalletName);

    if (userAccount.isEmpty()) {
      LedgerAccount ledgerAccount =
              LedgerAccount.builder()
                      .name(userWalletName)
                      .category(LedgerAccountCategory.LIABILITY)
                      .normality(LedgerAccountNormality.CREDIT)
                      .build();

      ledgerAccountRepo.save(ledgerAccount);

      userAccount = Optional.of(ledgerAccount);
    }

    if (transferToUserAccount.isEmpty()) {
      LedgerAccount ledgerAccount =
              LedgerAccount.builder()
                      .name(userWalletName)
                      .category(LedgerAccountCategory.LIABILITY)
                      .normality(LedgerAccountNormality.CREDIT)
                      .build();

      ledgerAccountRepo.save(ledgerAccount);

      transferToUserAccount = Optional.of(ledgerAccount);
    }

    // TRANSACTIONS
    LedgerTransaction ledgerTransaction =
            LedgerTransaction.builder()
                    .description(transactionDescription)
                    .transactionId(transactionId)
                    .transaction_type(transactionType)
                    .build();
    ledgerTransactionRepo.save(ledgerTransaction);

    //    ENTRIES
    LedgerEntry ledgerEntryForUser =
            LedgerEntry.builder()
                    .transaction(ledgerTransaction)
                    .account(userAccount.orElse(null))
                    .direction(LedgerAccountNormality.DEBIT)
                    .amount(amount)
                    .build();

    LedgerEntry ledgerEntryForTransferToUser =
            LedgerEntry.builder()
                    .transaction(ledgerTransaction)
                    .account(transferToUserAccount.orElse(null))
                    .direction(LedgerAccountNormality.CREDIT)
                    .amount(amount)
                    .build();

    ledgerEntryRepo.save(ledgerEntryForUser);
    ledgerEntryRepo.save(ledgerEntryForTransferToUser);

    return WalletResponse.builder().balance(newBalance.toString()).build();
  }


































}
