/* (C)2026 */
package org.worldquiz.repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.worldquiz.entities.EmailSendLog;

public interface EmailSendLogRepository extends MongoRepository<EmailSendLog, UUID> {
  long countBySentAtBetween(Instant start, Instant end);

  long countByUserIdAndSentAtBetween(UUID userId, Instant start, Instant end);

  Optional<EmailSendLog> findTopByUserIdOrderBySentAtDesc(UUID userId);
}
