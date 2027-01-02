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
  private final UserService userService;
  private final RefreshTokenRepository refreshTokenRepository;
  private final PasswordEncoder passwordEncoder;
  private final MailService mailService;
  private final PasswordResetTokenRepository passwordResetTokenRepository;

  public void forgotPassword(String email) {
    log.debug("Forgot password request email={}", email);
    User user = userService.getUserByEmail(email);
    String token = UUID.randomUUID().toString();
    Instant expiration = Instant.now().plus(Duration.ofHours(1));
    PasswordResetToken resetToken =
        new PasswordResetToken(UUID.randomUUID(), user.id(), token, expiration, Instant.now());
    passwordResetTokenRepository.deleteAllByUserId(user.id());
    passwordResetTokenRepository.save(resetToken);
    mailService.sendPasswordResetMail(user, token);
    log.info("Password reset email sent userId={}", user.id());
  }

  public void resetPassword(ResetPasswordRequest request) {
    log.debug("Reset password attempt");
    PasswordResetToken token =
        passwordResetTokenRepository
            .findByToken(request.getToken())
            .orElseThrow(() -> new InvalidTokenException("Invalid token"));
    if (token.expiresAt().isBefore(Instant.now()))
      throw new TokenExpiredException("Reset token expired");
    User user = userService.getUserById(token.userId());
    String hashedPassword = passwordEncoder.encode(request.getNewPassword());
    userService.saveUser(user.withNewPassword(hashedPassword));
    passwordResetTokenRepository.deleteByToken(token.token());
    refreshTokenRepository.deleteByUserId(user.id());
    log.info("Password reset successful userId={}", user.id());
  }
}
