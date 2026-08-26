package com.timmy.payments_wallets.repositories;

import com.timmy.payments_wallets.entities.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletRepository extends JpaRepository<Wallet, Integer> {
}
