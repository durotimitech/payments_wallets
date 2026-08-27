package com.timmy.payments_wallets.repositories;

import com.timmy.payments_wallets.entities.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, String> {
    // User_Id — underscore — tells Spring Data explicitly to traverse Wallet.user.id,
    // rather than guessing at property-name splitting
    Optional<Wallet> findByUser_Id(String userId);
}
