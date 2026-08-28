package com.timmy.payments_wallets.repositories;

import com.timmy.payments_wallets.entities.LedgerAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LedgerAccountRepository extends JpaRepository<LedgerAccount,Long> {
    Optional<LedgerAccount> findByName(String accountName);
}
