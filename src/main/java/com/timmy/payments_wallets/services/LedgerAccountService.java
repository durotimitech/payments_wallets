package com.timmy.payments_wallets.services;

import com.timmy.payments_wallets.entities.LedgerAccount;
import com.timmy.payments_wallets.enums.LedgerAccountCategory;
import com.timmy.payments_wallets.enums.LedgerAccountNormality;
import com.timmy.payments_wallets.enums.LedgerAccountType;
import com.timmy.payments_wallets.repositories.LedgerAccountRepository;
import org.springframework.stereotype.Service;

@Service
public class LedgerAccountService {

  private LedgerAccountRepository ledgerAccountRepo;

  public String getAccountName(LedgerAccountType ledgerAccountType, String userId) {
    switch (ledgerAccountType) {
      case USER_WALLET:
        return String.format("user_%s_wallet", userId);
      default:
        return null;
    }
  }

  public LedgerAccount getPlatformCashAccount() {

    var platformCashName = LedgerAccountType.PLATFORM_CASH.name();

    LedgerAccount platformCashAccount = ledgerAccountRepo.findByName(platformCashName).orElse(null);

    if (platformCashAccount == null) {
      LedgerAccount ledgerAccount =
          LedgerAccount.builder()
              .name(platformCashName)
              .category(LedgerAccountCategory.ASSET)
              .normality(LedgerAccountNormality.DEBIT)
              .build();

      ledgerAccountRepo.save(ledgerAccount);

      platformCashAccount = ledgerAccount;
    }

    return platformCashAccount;
  }

  public LedgerAccount getUserAccount(String userId) {
    var userWalletName = String.format("user_%s_wallet", userId);

    LedgerAccount userAccount = ledgerAccountRepo.findByName(userWalletName).orElse(null);

    if (userAccount == null) {
      LedgerAccount ledgerAccount =
          LedgerAccount.builder()
              .name(userWalletName)
              .category(LedgerAccountCategory.LIABILITY)
              .normality(LedgerAccountNormality.CREDIT)
              .build();

      ledgerAccountRepo.save(ledgerAccount);

      userAccount = ledgerAccount;
    }

    return userAccount;
  }

  public LedgerAccount getPaystackProcessingFeeAccount() {
    var paystackProcessingFeeName = LedgerAccountType.PAYSTACK_PROCESSING_FEE.name();

    LedgerAccount paystackFeeAccount =
        ledgerAccountRepo.findByName(paystackProcessingFeeName).orElse(null);

    if (paystackFeeAccount == null) {
      LedgerAccount ledgerAccount =
          LedgerAccount.builder()
              .name(paystackProcessingFeeName)
              .category(LedgerAccountCategory.EXPENSE)
              .normality(LedgerAccountNormality.DEBIT)
              .build();

      ledgerAccountRepo.save(ledgerAccount);

      paystackFeeAccount = ledgerAccount;
    }

    return paystackFeeAccount;
  }
}
