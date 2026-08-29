package com.timmy.payments_wallets.services;

import com.timmy.payments_wallets.daos.wallet.WalletResponse;
import com.timmy.payments_wallets.entities.Wallet;
import com.timmy.payments_wallets.repositories.WalletRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WalletService {
  private final WalletRepository walletRepository;
  private final LedgerService ledgerService;

  public WalletResponse getWalletByUserId(String userId) {
    Wallet wallet =
        walletRepository
            .findByUserId(userId)
            .orElseThrow(() -> new IllegalStateException("wallet not found"));

    return WalletResponse.builder().balance(wallet.getBalance().toString()).build();
  }

  public WalletResponse fundWallet(String userId, BigDecimal amount) {
    if (amount.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("Amount must be greater than zero");
    }

    Wallet wallet =
        walletRepository
            .findByUserId(userId)
            .orElseThrow(() -> new IllegalStateException("wallet not found"));

    var newBalance = wallet.getBalance().add(amount);

    wallet.setBalance(newBalance);
    walletRepository.save(wallet);

    ledgerService.fundWalletLedger(userId, amount);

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

    ledgerService.transferFundsLedger(ownerUserId, transferToUserId, amount);

    return WalletResponse.builder().balance(newBalance.toString()).build();
  }

  public WalletResponse withdrawFunds(String userId, BigDecimal amount) {
    Wallet wallet =
        walletRepository
            .findByUserId(userId)
            .orElseThrow(() -> new IllegalStateException("wallet not found"));
    var newBalance = wallet.getBalance().subtract(amount);

    if (wallet.getBalance().compareTo(amount) < 0) {
      throw new IllegalArgumentException("Amount cannot be greater than your balance");
    }

    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("Amount must be positive");
    }

    wallet.setBalance(newBalance);
    walletRepository.save(wallet);

    return WalletResponse.builder().balance(newBalance.toString()).build();
  }
}
