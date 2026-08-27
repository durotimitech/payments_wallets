package com.timmy.payments_wallets.controllers;

import com.timmy.payments_wallets.daos.wallet.WalletResponse;
import com.timmy.payments_wallets.entities.User;
import com.timmy.payments_wallets.services.WalletService;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
public class WalletController {
  private final WalletService walletService;

  @GetMapping("/me")
  public ResponseEntity<WalletResponse> getCurrentWallet(@AuthenticationPrincipal User user) {
    return ResponseEntity.ok(walletService.getWalletByUserId(user.getId()));
  }
}
