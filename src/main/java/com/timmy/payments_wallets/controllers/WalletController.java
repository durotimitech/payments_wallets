package com.timmy.payments_wallets.controllers;

import com.timmy.payments_wallets.entities.Wallet;
import com.timmy.payments_wallets.services.WalletService;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
public class WalletController {
  private final WalletService walletService;
}
