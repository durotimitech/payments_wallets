package com.timmy.payments_wallets.services;

import com.timmy.payments_wallets.entities.Wallet;
import com.timmy.payments_wallets.repositories.WalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WalletService {
    private WalletRepository walletRepository;

    @Autowired
    public void setWalletRepository(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    public List<Wallet> getAllWallets() {
        return walletRepository.findAll();
    }

    public Wallet getWalletById(int walletId) {
        return walletRepository.findById(walletId)
                .orElseThrow(() -> new IllegalStateException("Id not found"));
    }

    public void createWallet(Wallet wallet) {
        walletRepository.save(wallet);
    }
}
