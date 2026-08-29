package com.timmy.payments_wallets.daos.wallet;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record FundWalletRequest(
    @NotNull(message = "amount is required") @Positive BigDecimal amount) {}
