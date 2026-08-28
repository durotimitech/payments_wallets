package com.timmy.payments_wallets.entities;

import com.timmy.payments_wallets.enums.LedgerAccountCategory;
import com.timmy.payments_wallets.enums.LedgerAccountNormality;
import jakarta.persistence.*;
import java.util.Collection;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.checkerframework.common.aliasing.qual.Unique;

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

  @Builder.Default private Date createdAt = new Date();

  @Builder.Default private Date updatedAt = new Date();

  @Unique
  private String name;
}
