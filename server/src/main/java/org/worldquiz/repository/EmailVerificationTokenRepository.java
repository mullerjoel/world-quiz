/* (C)2026 */
package org.worldquiz.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.worldquiz.entities.EmailVerificationToken;

public interface EmailVerificationTokenRepository
    extends MongoRepository<EmailVerificationToken, UUID> {
  Optional<EmailVerificationToken> findByToken(String token);

  List<EmailVerificationToken> findAllByStoredBetween(Instant start, Instant end);

  void deleteAllByUserId(UUID userId);

  void deleteByToken(String token);
}
