package com.timmy.payments_wallets.services;

import com.timmy.payments_wallets.daos.user.UserResponse;
import com.timmy.payments_wallets.entities.User;
import com.timmy.payments_wallets.repositories.UserRepository;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserService {
  private UserRepository userRepository;

  public List<UserResponse> getUsers() {
    List<User> allUsers = userRepository.findAll();

    return allUsers.stream()
        .map(
            user ->
                UserResponse.builder()
                    .firstName(user.getFirstName())
                    .lastName(user.getLastName())
                    .id(user.getId())
                    .build())
        .toList();
  }
}
