package com.timmy.payments_wallets.daos.wallet;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class FundWalletRequest {
    @NotNull(message = "amount is required")
    private BigDecimal amount;
}
