/* (C)2026 */
package org.worldquiz.service;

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
public class AuthService {
  private final UserService userService;
  private final RefreshTokenRepository refreshTokenRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final EmailVerificationService emailVerificationService;

  public void register(RegisterRequest request, String frontendBaseUrl) {
    log.debug("Register attempt username={} email={}", request.getUsername(), request.getEmail());
    String hashedPassword = passwordEncoder.encode(request.getPassword());
    User user =
        new User(
            UUID.randomUUID(), request.getUsername(), request.getEmail(), hashedPassword, false);
    userService.saveUser(user);
    log.info("User registered successfully userId={}", user.id());
    this.emailVerificationService.sendVerification(user, frontendBaseUrl);
  }

  public TokenResponse login(LoginRequest request) {
    log.debug("Login attempt identifier={}", request.getUsernameOrEmail());
    User user = userService.getUserByUsernameOrEmail(request.getUsernameOrEmail());
    if (!passwordEncoder.matches(request.getPassword(), user.password())) {
      log.warn("Login failed - user not found identifier={}", request.getUsernameOrEmail());
      throw new ValidationException("Invalid credentials");
    }
    log.info("Login successful userId={}", user.id());
    return getNewAuthResponse(user);
  }

  public TokenResponse refresh(RefreshTokenRequest refreshToken) {
    log.debug("Refresh token attempt");
    RefreshToken stored =
        refreshTokenRepository
            .findByToken(refreshToken.getRefreshToken())
            .orElseThrow(() -> {
              log.warn("Refresh failed - invalid token");
              return new InvalidTokenException("Invalid refresh token");
            });
    if (stored.expiresAt().isBefore(Instant.now())) {
      log.warn("Refresh failed - expired token userId={}", stored.userId());
      throw new TokenExpiredException("Refresh token expired");
    }
    refreshTokenRepository.delete(stored);
    User user = userService.getUserById(stored.userId());
    log.info("Refresh successful userId={}", user.id());
    return getNewAuthResponse(user);
  }

  private TokenResponse getNewAuthResponse(User user) {
    String newAccessToken = jwtService.generateAccessToken(user);
    String newRefreshToken = jwtService.generateRefreshToken(user);
    refreshTokenRepository.save(
        new RefreshToken(
            UUID.randomUUID(),
            user.id(),
            newRefreshToken,
            jwtService.getRefreshTokenExpirationInstant()));
    return new TokenResponse(newAccessToken, newRefreshToken);
  }
}
