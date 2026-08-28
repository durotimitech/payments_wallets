package com.timmy.payments_wallets.services;

import com.timmy.payments_wallets.entities.LedgerTransaction;
import com.timmy.payments_wallets.enums.LedgerTransactionType;
import com.timmy.payments_wallets.repositories.LedgerTransactionRepository;
import java.math.BigDecimal;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@NoArgsConstructor
public class LedgerService {

  private LedgerTransactionRepository ledgerTransactionRepo;
  private LedgerEntryService ledgerEntryService;

  public void fundWalletLedger(String userId, BigDecimal amount) {
    String transactionId = new Date().toString();
    String transactionDescription =
        String.format("User with id %s, funded their wallet with amount: %s", userId, amount);

    LedgerTransaction ledgerTransaction =
        LedgerTransaction.builder()
            .description(transactionDescription)
            .transactionId(transactionId)
            .transaction_type(LedgerTransactionType.WALLET_FUNDING)
            .build();
    ledgerTransactionRepo.save(ledgerTransaction);

    ledgerEntryService.createFundWalletEntries(ledgerTransaction, amount, userId);
  }

  public void transferFundsLedger(String ownerUserId, String transferToUserId, BigDecimal amount) {
    String transactionId = new Date().toString();
    String transactionDescription =
        String.format(
            "User with id %s, transferred amount: %s to user with id %s",
            ownerUserId, amount, transferToUserId);

    LedgerTransaction ledgerTransaction =
        LedgerTransaction.builder()
            .description(transactionDescription)
            .transactionId(transactionId)
            .transaction_type(LedgerTransactionType.FUNDS_TRANSFER)
            .build();
    ledgerTransactionRepo.save(ledgerTransaction);

    ledgerEntryService.createTransferFundWalletEntries(
        ledgerTransaction, amount, ownerUserId, transferToUserId);
  }
}
