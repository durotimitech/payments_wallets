package com.timmy.payments_wallets.repositories;

import com.timmy.payments_wallets.entities.LedgerTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LedgerTransactionRepository extends JpaRepository<LedgerTransaction, Long> {}
