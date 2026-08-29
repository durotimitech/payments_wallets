package com.timmy.payments_wallets.daos.wallet;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record TransferFundsRequest(
    @NotBlank(message = "userId cannot be empty") String userId,
    @NotNull(message = "amount cannot be empty") BigDecimal amount) {}
