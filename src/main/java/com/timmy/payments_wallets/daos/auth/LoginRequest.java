package com.timmy.payments_wallets.daos.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequest {

  @NotBlank(message = "email is required")
  @Email(message = "email must be a valid email address")
  private String email;

  @NotBlank(message = "password is required")
  @Length(min = 6, message = "password must be at least 6 characters")
  private String password;
}
