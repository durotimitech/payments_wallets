package com.timmy.payments_wallets.daos.wallet;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WalletResponse {
    private String balance;
}
