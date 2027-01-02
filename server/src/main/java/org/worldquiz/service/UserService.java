package org.worldquiz.service;

import com.mongodb.DuplicateKeyException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.worldquiz.entities.User;
import org.worldquiz.exceptions.UserAlreadyExistsException;
import org.worldquiz.exceptions.UserNotFoundException;
import org.worldquiz.model.UserResponse;
import org.worldquiz.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
  private final UserRepository userRepository;

  public User saveUser(User user) {
    try {
      return userRepository.save(user);
    } catch (DuplicateKeyException e) {
      log.warn("Register failed - user already exists username={}", user.username());
      throw new UserAlreadyExistsException("User already exists");
    }
  }

  public User getUserByEmail(String email) {
    return userRepository
        .findByEmail(email)
        .orElseThrow(
            () -> new UserNotFoundException("User with email " + email + " does not exist"));
  }

  public User getUserByUsernameOrEmail(String usernameOrEmail) {
    return userRepository
        .findByUsername(usernameOrEmail)
        .or(() -> userRepository.findByEmail(usernameOrEmail))
        .orElseThrow(() ->
            new UserNotFoundException(
                "User with username or email " + usernameOrEmail + " does not exist"));
  }

  public User getUserById(UUID userId) {
    return userRepository
        .findById(userId)
        .orElseThrow(() -> new UserNotFoundException("user not found"));
  }

  public User getCurrentUser() {
    var auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth != null && auth.getPrincipal() instanceof User user) {
      return user;
    }
    throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
  }

  public UUID getCurrentUserId() {
    return getCurrentUser().id();
  }

  public UserResponse getMe() {
    User user = getCurrentUser();
    return new UserResponse(user.username(), user.email(), user.emailConfirmed());
  }
}
