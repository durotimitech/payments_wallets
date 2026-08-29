package com.timmy.payments_wallets.controllers;

import com.timmy.payments_wallets.daos.wallet.FundWalletRequest;
import com.timmy.payments_wallets.daos.wallet.TransferFundsRequest;
import com.timmy.payments_wallets.daos.wallet.WalletResponse;
import com.timmy.payments_wallets.entities.User;
import com.timmy.payments_wallets.services.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

  @PostMapping("/fund")
  public ResponseEntity<WalletResponse> fundWallet(
      @AuthenticationPrincipal User user, @Valid @RequestBody FundWalletRequest request) {
    return ResponseEntity.ok(walletService.fundWallet(user.getId(), request.amount()));
  }

  @PostMapping("/transfer")
  public ResponseEntity<WalletResponse> transferFundsToAnotherUser(
      @AuthenticationPrincipal User user, @Valid @RequestBody TransferFundsRequest request) {
    return ResponseEntity.ok(
        walletService.transferFunds(user.getId(), request.userId(), request.amount()));
  }

  @PostMapping("/withdraw")
  public ResponseEntity<WalletResponse> withdrawFunds(
      @AuthenticationPrincipal User user, @Valid @RequestBody FundWalletRequest request) {
    return ResponseEntity.ok(walletService.withdrawFunds(user.getId(), request.amount()));
  }
}
