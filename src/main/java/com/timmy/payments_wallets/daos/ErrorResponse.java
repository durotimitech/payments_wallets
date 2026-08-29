package com.timmy.payments_wallets.daos;

import java.util.Map;
import lombok.Builder;

@Builder
public record ErrorResponse(Map<String, String> errors) {}
