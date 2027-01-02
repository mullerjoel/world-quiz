package org.worldquiz.service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.worldquiz.entities.*;
import org.worldquiz.exceptions.*;
import org.worldquiz.model.*;
import org.worldquiz.repository.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailVerificationService {
  private final UserRepository userRepository;
  private final UserService userService;
  private final MailService mailService;
  private final EmailVerificationTokenRepository emailVerificationTokenRepository;

  public void verifyEmail(VerifyEmailRequest request) {
    log.debug("Email verification attempt");
    EmailVerificationToken token =
        emailVerificationTokenRepository
            .findByToken(request.getToken())
            .orElseThrow(() -> new InvalidTokenException("Token does not exist"));
    if (token.expiresAt().isBefore(Instant.now()))
      throw new TokenExpiredException("Verify Mail token expired");
    User user = userService.getUserById(token.userId());
    checkAlreadyConfirmed(user);
    emailVerificationTokenRepository.deleteByToken(token.token());
    userRepository.save(user.confirmEmail());
    log.info("Email verified successfully userId={}", user.id());
  }

  public void resendVerification(ResendVerificationRequest resendVerificationRequest) {
    log.debug("Resend verification request");
    User user = userService.getUserByEmail(resendVerificationRequest.getEmail());
    sendVerification(user);
  }

  public void sendVerification(User user) {
    log.debug("Sending verification email");
    checkAlreadyConfirmed(user);
    String token = UUID.randomUUID().toString();
    Instant expiration = Instant.now().plus(Duration.ofHours(24));
    EmailVerificationToken emailVerificationToken =
        new EmailVerificationToken(UUID.randomUUID(), user.id(), token, expiration, Instant.now());
    emailVerificationTokenRepository.deleteAllByUserId(user.id());
    emailVerificationTokenRepository.save(emailVerificationToken);
    mailService.sendEmailVerificationMail(user, token);
    log.info("Verification email sent userId={}", user.id());
  }

  private void checkAlreadyConfirmed(User user) {
    if (user.emailConfirmed()) throw new EmailAlreadyConfirmedException("Email Already confirmed");
  }
}
