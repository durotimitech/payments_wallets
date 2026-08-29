package com.timmy.payments_wallets.services;

import com.timmy.payments_wallets.entities.LedgerAccount;
import com.timmy.payments_wallets.entities.LedgerEntry;
import com.timmy.payments_wallets.entities.LedgerTransaction;
import com.timmy.payments_wallets.enums.LedgerAccountNormality;
import com.timmy.payments_wallets.repositories.LedgerEntryRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LedgerEntryService {

  private final LedgerAccountService ledgerAccountService;
  private final LedgerEntryRepository ledgerEntryRepo;

  public void createFundWalletEntries(
      LedgerTransaction ledgerTransaction, BigDecimal amount, String userId) {
    BigDecimal paystackFeeAmount = amount.multiply(new BigDecimal("0.015"));
    BigDecimal platformCashAmount = amount.subtract(paystackFeeAmount);

    LedgerAccount platformCashAccount = ledgerAccountService.getPlatformCashAccount();
    LedgerAccount userAccount = ledgerAccountService.getUserAccount(userId);
    LedgerAccount paystackFeeAccount = ledgerAccountService.getPaystackProcessingFeeAccount();

    LedgerEntry ledgerEntryForPlatformCash =
        LedgerEntry.builder()
            .transaction(ledgerTransaction)
            .account(platformCashAccount)
            .direction(LedgerAccountNormality.DEBIT)
            .amount(platformCashAmount)
            .build();

    LedgerEntry ledgerEntryForPaystack =
        LedgerEntry.builder()
            .transaction(ledgerTransaction)
            .account(paystackFeeAccount)
            .direction(LedgerAccountNormality.DEBIT)
            .amount(paystackFeeAmount)
            .build();

    LedgerEntry ledgerEntryForUser =
        LedgerEntry.builder()
            .transaction(ledgerTransaction)
            .account(userAccount)
            .direction(LedgerAccountNormality.CREDIT)
            .amount(amount)
            .build();

    ledgerEntryRepo.save(ledgerEntryForPlatformCash);
    ledgerEntryRepo.save(ledgerEntryForPaystack);
    ledgerEntryRepo.save(ledgerEntryForUser);
  }

  public void createTransferFundWalletEntries(
      LedgerTransaction ledgerTransaction,
      BigDecimal amount,
      String userId,
      String transferToUserId) {
    LedgerAccount userAccount = ledgerAccountService.getUserAccount(userId);
    LedgerAccount transferToUserAccount = ledgerAccountService.getUserAccount(transferToUserId);

    LedgerEntry ledgerEntryForUser =
        LedgerEntry.builder()
            .transaction(ledgerTransaction)
            .account(userAccount)
            .direction(LedgerAccountNormality.DEBIT)
            .amount(amount)
            .build();

    LedgerEntry ledgerEntryForTransferToUser =
        LedgerEntry.builder()
            .transaction(ledgerTransaction)
            .account(transferToUserAccount)
            .direction(LedgerAccountNormality.CREDIT)
            .amount(amount)
            .build();

    ledgerEntryRepo.save(ledgerEntryForUser);
    ledgerEntryRepo.save(ledgerEntryForTransferToUser);
  }
}
