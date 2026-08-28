package com.timmy.payments_wallets.daos.wallet;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FundWalletRequest {
  @NotNull(message = "amount is required")
  private BigDecimal amount;
}
