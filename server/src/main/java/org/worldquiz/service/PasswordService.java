package org.worldquiz.service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.worldquiz.entities.*;
import org.worldquiz.exceptions.*;
import org.worldquiz.model.*;
import org.worldquiz.repository.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordService {
  private final UserRepository userRepository;
  private final RefreshTokenRepository refreshTokenRepository;
  private final PasswordEncoder passwordEncoder;
  private final MailService mailService;
  private final PasswordResetTokenRepository passwordResetTokenRepository;
  private final UserService userService;

  public void forgotPassword(String email, String frontendBaseUrl) {
    log.info("Forgot password request email={}", email);
    User user = userService.getUserByEmail(email);
    String token = UUID.randomUUID().toString();

    Instant expiration = Instant.now().plus(Duration.ofHours(1));

    PasswordResetToken resetToken =
        new PasswordResetToken(UUID.randomUUID(), user.id(), token, expiration, Instant.now());

    passwordResetTokenRepository.deleteAllByUserId(user.id());

    passwordResetTokenRepository.save(resetToken);

    mailService.sendPasswordResetMail(user.username(), user.email(), token, frontendBaseUrl);

    log.info("Password reset email sent userId={}", user.id());
  }

  public void resetPassword(ResetPasswordRequest request) {
    log.info("Reset password attempt");

    PasswordResetToken token =
        passwordResetTokenRepository
            .findByToken(request.getToken())
            .orElseThrow(() -> new InvalidTokenException("Invalid token"));

    if (token.expiresAt().isBefore(Instant.now())) {
      throw new TokenExpiredException("Reset token expired");
    }

    User user =
        userRepository
            .findById(token.userId())
            .orElseThrow(() -> new UserNotFoundException("User not found"));

    String hashedPassword = passwordEncoder.encode(request.getNewPassword());

    User updatedUser = user.withNewPassword(hashedPassword);

    userRepository.save(updatedUser);
    passwordResetTokenRepository.deleteByToken(token.token());
    refreshTokenRepository.deleteByUserId(user.id());

    log.info("Password reset successful userId={}", user.id());
  }
}
