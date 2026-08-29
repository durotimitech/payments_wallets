package com.timmy.payments_wallets.services;

import com.timmy.payments_wallets.config.JwtService;
import com.timmy.payments_wallets.daos.auth.AuthenticationResponse;
import com.timmy.payments_wallets.daos.auth.LoginRequest;
import com.timmy.payments_wallets.daos.auth.SignupRequest;
import com.timmy.payments_wallets.entities.User;
import com.timmy.payments_wallets.entities.Wallet;
import com.timmy.payments_wallets.enums.UserRole;
import com.timmy.payments_wallets.exceptions.EmailAlreadyInUseException;
import com.timmy.payments_wallets.repositories.UserRepository;
import com.timmy.payments_wallets.repositories.WalletRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
  private final UserRepository userRepository;
  private final WalletRepository walletRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final AuthenticationManager authenticationManager;

  public AuthenticationResponse signup(SignupRequest request) {
    // Check if user exists
    Optional<User> userExists = userRepository.findByEmail(request.email());
    if (userExists.isPresent()) {

      throw new EmailAlreadyInUseException("email is already in use: " + request.email());
    }

    // Save User to db
    var user =
        User.builder()
            .firstName(request.firstName())
            .lastName(request.lastName())
            .email(request.email())
            .password(passwordEncoder.encode(request.password()))
            .role(UserRole.USER)
            .build();

    User createdUser = userRepository.save(user);

    // Create wallet for user
    Wallet wallet = Wallet.builder().user(createdUser).build();

    walletRepository.save(wallet);

    // Generate token
    var token = jwtService.generateToken(user);

    return AuthenticationResponse.builder().token(token).build();
  }

  public AuthenticationResponse login(LoginRequest request) {
    authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(request.email(), request.password()));

    User user =
        userRepository
            .findByEmail(request.email())
            .orElseThrow(
                () ->
                    new UsernameNotFoundException(
                        "User not found with email: " + request.email()));

    var token = jwtService.generateToken(user);

    return AuthenticationResponse.builder().token(token).build();
  }
}
