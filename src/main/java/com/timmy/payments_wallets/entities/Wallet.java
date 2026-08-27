package com.timmy.payments_wallets.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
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
  @JoinColumn(name="user_id", nullable=false, unique=true)
  private User user;

  @Builder.Default
  private BigDecimal balance = BigDecimal.ZERO;

  @Builder.Default
  private Date createdAt = new Date();

  @Builder.Default
  private Date updatedAt  = new Date();
}
