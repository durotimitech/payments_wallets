package com.timmy.payments_wallets.controllers;

import com.timmy.payments_wallets.entities.Wallet;
import com.timmy.payments_wallets.services.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("wallets")
public class WalletController {
    private WalletService walletService;

    @Autowired
    public void setWalletService(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping
    public List<Wallet> getWallets() {
        return walletService.getAllWallets();
    }

    @GetMapping("{walletId}")
    public Wallet getWalletById(
            @PathVariable("walletId") int walletId
    ) {
        return walletService.getWalletById(walletId);
    }

    @PostMapping
    public Wallet createWallet(@RequestBody Wallet wallet) {
        walletService.createWallet(wallet);
        return wallet;
    }
}
