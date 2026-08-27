package com.timmy.payments_wallets.services;

import com.timmy.payments_wallets.daos.wallet.WalletResponse;
import com.timmy.payments_wallets.entities.Wallet;
import com.timmy.payments_wallets.repositories.WalletRepository;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@AllArgsConstructor
public class WalletService {
  private WalletRepository walletRepository;

  public WalletResponse getWalletByUserId(String userId) {
    Wallet wallet =  walletRepository
        .findByUser_Id(userId)
        .orElseThrow(() -> new IllegalStateException("wallet not found"));

    return WalletResponse
            .builder()
            .balance(wallet.getBalance().toString())
            .build();
  }

  public WalletResponse fundWallet(String userId, BigDecimal amount) {
    Wallet wallet =  walletRepository
            .findByUser_Id(userId)
            .orElseThrow(() -> new IllegalStateException("wallet not found"));

    var newBalance = wallet.getBalance().add(amount);

    wallet.setBalance(newBalance);
    walletRepository.save(wallet);

    return WalletResponse.builder()
            .balance(newBalance.toString())
            .build();
  }
}
