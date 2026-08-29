package com.timmy.payments_wallets.daos.user;

import lombok.Builder;

@Builder
public record UserResponse(String id, String firstName, String lastName) {}
