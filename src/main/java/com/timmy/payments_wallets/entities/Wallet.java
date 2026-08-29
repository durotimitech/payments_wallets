package com.timmy.payments_wallets.entities;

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
public class Wallet {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private String id;

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "userId", nullable = false, unique = true)
  private User user;

  @Builder.Default private BigDecimal balance = BigDecimal.ZERO;

  @Builder.Default @CreationTimestamp private Instant createdAt;

  @Builder.Default @UpdateTimestamp private Instant updatedAt;
}
