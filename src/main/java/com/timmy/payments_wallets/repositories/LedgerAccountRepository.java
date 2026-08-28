package com.timmy.payments_wallets.repositories;

import com.timmy.payments_wallets.entities.LedgerAccount;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LedgerAccountRepository extends JpaRepository<LedgerAccount, Long> {
  Optional<LedgerAccount> findByName(String accountName);
}
