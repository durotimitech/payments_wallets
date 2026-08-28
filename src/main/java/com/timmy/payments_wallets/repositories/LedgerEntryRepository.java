package com.timmy.payments_wallets.repositories;

import com.timmy.payments_wallets.entities.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {
}
