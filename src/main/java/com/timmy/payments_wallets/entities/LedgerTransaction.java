package com.timmy.payments_wallets.entities;

import com.timmy.payments_wallets.enums.LedgerTransactionType;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Collection;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class LedgerTransaction {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private String id;

  @OneToMany(mappedBy = "transaction", cascade = CascadeType.ALL)
  private Collection<LedgerEntry> entries;

  @Enumerated(EnumType.STRING)
  private LedgerTransactionType transaction_type;

  @Builder.Default @CreationTimestamp
  private Instant createdAt;

  @Builder.Default @UpdateTimestamp
  private Instant updatedAt;

  private String description;
  private String transactionId;
}
