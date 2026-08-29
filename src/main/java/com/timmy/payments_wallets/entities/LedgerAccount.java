package com.timmy.payments_wallets.entities;

import com.timmy.payments_wallets.enums.LedgerAccountCategory;
import com.timmy.payments_wallets.enums.LedgerAccountNormality;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.Collection;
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
public class LedgerAccount {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private String id;

  @OneToMany(mappedBy = "account", cascade = CascadeType.ALL)
  private Collection<LedgerEntry> entries;

  @Enumerated(EnumType.STRING)
  private LedgerAccountCategory category;

  @Enumerated(EnumType.STRING)
  private LedgerAccountNormality normality;

  @CreationTimestamp private Instant createdAt;

  @UpdateTimestamp private Instant updatedAt;

  @Column(nullable = false, unique = true)
  private String name;
}
