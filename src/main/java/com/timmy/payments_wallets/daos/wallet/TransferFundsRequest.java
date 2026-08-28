package com.timmy.payments_wallets.daos.wallet;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferFundsRequest {
  @NotNull(message = "userId cannot be empty")
  private String userId;

  @NotNull(message = "amount cannot be empty")
  private BigDecimal amount;
}
