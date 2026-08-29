package com.timmy.payments_wallets.entities;

import com.timmy.payments_wallets.enums.LedgerAccountNormality;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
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
public class LedgerEntry {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private String id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "transactionId", nullable = false)
  private LedgerTransaction transaction;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "accountId", nullable = false)
  private LedgerAccount account;

  @Enumerated(EnumType.STRING)
  private LedgerAccountNormality direction;

  @Builder.Default @CreationTimestamp
  private Instant createdAt;

  @Builder.Default @UpdateTimestamp
  private Instant updatedAt;

  private BigDecimal amount;
}
