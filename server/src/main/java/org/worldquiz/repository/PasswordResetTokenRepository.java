/* (C)2026 */
package org.worldquiz.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.worldquiz.entities.PasswordResetToken;

public interface PasswordResetTokenRepository extends MongoRepository<PasswordResetToken, UUID> {
  Optional<PasswordResetToken> findByToken(String token);

  void deleteByToken(String token);

  void deleteAllByUserId(UUID userId);
}
