/* (C)2026 */
package org.worldquiz.service;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;
import kong.unirest.HttpResponse;
import kong.unirest.JsonNode;
import kong.unirest.Unirest;
import kong.unirest.UnirestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.worldquiz.entities.EmailSendLog;
import org.worldquiz.entities.User;
import org.worldquiz.exceptions.EmailSendException;
import org.worldquiz.exceptions.TooManyMailsSentException;
import org.worldquiz.repository.EmailSendLogRepository;

@Service
@Slf4j
@RequiredArgsConstructor
public class MailService {
  private final EmailSendLogRepository emailSendLogRepository;
  private final UserService userService;
  private final HttpServletRequest httpRequest;

  @Value("${mailgun.key}")
  private String apiKey;

  @Value("${mailgun.url}")
  private String url;

  @Value("${mailgun.sender}")
  private String senderEmail;

  @Value("${mailgun.threshold.max}")
  private int maxNumberOfMails;

  @Value("${mailgun.threshold.user}")
  private int maxNumberOfMailsPerUser;

  private String getFrontendBaseUrl() {
    return httpRequest.getHeader("Origin");
  }

  private void checkThreshold(User user) {
    UUID userId = userService.getCurrentUserId();
    ZoneId zone = ZoneId.systemDefault();
    LocalDate today = LocalDate.now(zone);
    Instant start = today.atStartOfDay(zone).toInstant();
    Instant end = today.plusDays(1).atStartOfDay(zone).toInstant();
    long totalToday = emailSendLogRepository.countBySentAtBetween(start, end);
    long userToday = emailSendLogRepository.countByUserIdAndSentAtBetween(userId, start, end);
    if (totalToday >= this.maxNumberOfMails || userToday >= maxNumberOfMailsPerUser)
      throw new TooManyMailsSentException("Too Many Mails sent for today, try again Tomorrow");
    Optional<EmailSendLog> lastMail =
        emailSendLogRepository.findTopByUserIdOrderBySentAtDesc(userId);
    if (lastMail.isPresent() && lastMail.get().sentAt().isAfter(Instant.now().minusSeconds(60)))
      throw new TooManyMailsSentException("Please wait before requesting another email");
  }

  public void sendEmailVerificationMail(User user, String token) throws UnirestException {
    String subject = "World Quiz Email verification";
    String body =
        "Hello "
            + user.username()
            + "\n\nYour link to verify the email: "
            + getFrontendBaseUrl()
            + "/verify/"
            + token;
    sendMail(user, subject, body);
  }

  public void sendPasswordResetMail(User user, String token) throws UnirestException {
    String subject = "World Quiz Email Password Reset";
    String body =
        "Hello "
            + user.username()
            + "\n\nYour link to reset the password: "
            + getFrontendBaseUrl()
            + "/reset-password/"
            + token;
    sendMail(user, subject, body);
  }

  public void sendMail(User user, String subject, String body) {
    checkThreshold(user);
    try {
      HttpResponse<JsonNode> request =
          Unirest.post(url)
              .basicAuth("api", apiKey)
              .queryString("from", "World Quiz <" + senderEmail + ">")
              .queryString("to", user.username() + "<" + user.email() + ">")
              .queryString("subject", subject)
              .queryString("text", body)
              .asJson();
      log.info("mail sent successfully");
      log.info(request.getBody().toString());
    } catch (UnirestException e) {
      log.error("failed to send email to {} {}", user.email(), e.getMessage());
      throw new EmailSendException("Failed to send email");
    }
    emailSendLogRepository.save(new EmailSendLog(UUID.randomUUID(), user.id(), Instant.now()));
  }
}
