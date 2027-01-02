package org.worldquiz.service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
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
  private final EmailSendLogRepository emailSendLogRepository;

  @Value("${mailgun.threshold.max}")
  private int maxNumberOfMails;

  @Value("${mailgun.threshold.user}")
  private int maxNumberOfMailsPerUser;

  public void resendVerification(String email, String frontendBaseUrl) {
    log.info("Resend verification request email={}", email);
    User user = userService.getUserByEmail(email);
    sendVerification(user, frontendBaseUrl);
  }

  public void verifyEmail(VerifyEmailRequest request) {
    log.info("Email verification attempt");

    EmailVerificationToken token =
        emailVerificationTokenRepository
            .findByToken(request.getToken())
            .orElseThrow(() -> {
              log.warn("Email verification failed - invalid token");
              return new InvalidTokenException("Token does not exist");
            });

    if (token.expiresAt().isBefore(Instant.now())) {
      log.warn("Email verification failed - expired token userId={}", token.userId());
      throw new TokenExpiredException("Verify Mail token expired");
    }

    User user =
        userRepository
            .findById(token.userId())
            .orElseThrow(() -> new UserNotFoundException("User not found"));

    if (user.emailConfirmed()) {
      log.warn("Email verification skipped - already confirmed userId={}", user.id());
      throw new EmailAlreadyConfirmedException("Email Already confirmed");
    }

    emailVerificationTokenRepository.deleteByToken(token.token());
    userRepository.save(user.confirmEmail());

    log.info("Email verified successfully userId={}", user.id());
  }

  public void sendVerification(User user, String frontendBaseUrl) {
    log.info("Sending verification email userId={}", user.id());

    ZoneId zone = ZoneId.systemDefault();
    LocalDate today = LocalDate.now(zone);

    Instant start = today.atStartOfDay(zone).toInstant();
    Instant end = today.plusDays(1).atStartOfDay(zone).toInstant();

    long totalToday = emailSendLogRepository.countBySentAtBetween(start, end);
    long userToday = emailSendLogRepository.countByUserIdAndSentAtBetween(user.id(), start, end);

    if (totalToday >= this.maxNumberOfMails || userToday >= maxNumberOfMailsPerUser) {
      log.warn("Email limit reached userId={}", user.id());
      throw new TooManyMailsSentException("Too Many Mails sent for today, try again Tomorrow");
    }

    Optional<EmailSendLog> lastMail =
        emailSendLogRepository.findTopByUserIdOrderBySentAtDesc(user.id());

    if (lastMail.isPresent() && lastMail.get().sentAt().isAfter(Instant.now().minusSeconds(60))) {
      log.warn("Email rate limit hit userId={}", user.id());
      throw new TooManyMailsSentException("Please wait before requesting another email");
    }

    if (user.emailConfirmed()) {
      log.warn("Email already confirmed userId={}", user.id());
      throw new EmailAlreadyConfirmedException("Email Already confirmed");
    }

    String token = UUID.randomUUID().toString();
    Instant expiration = Instant.now().plus(Duration.ofHours(24));

    EmailVerificationToken emailVerificationToken =
        new EmailVerificationToken(UUID.randomUUID(), user.id(), token, expiration, Instant.now());

    emailVerificationTokenRepository.deleteAllByUserId(user.id());
    emailVerificationTokenRepository.save(emailVerificationToken);

    emailSendLogRepository.save(new EmailSendLog(UUID.randomUUID(), user.id(), Instant.now()));

    mailService.sendEmailVerificationMail(user.username(), user.email(), token, frontendBaseUrl);

    log.info("Verification email sent userId={}", user.id());
  }
}
