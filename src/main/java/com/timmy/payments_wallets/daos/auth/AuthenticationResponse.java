package com.timmy.payments_wallets.daos.auth;

import lombok.Builder;

@Builder
public record AuthenticationResponse(String token) {}
