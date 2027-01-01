/* (C)2026 */
package org.worldquiz.repository;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.worldquiz.entities.RefreshToken;

public interface RefreshTokenRepository extends MongoRepository<RefreshToken, UUID> {
  Optional<RefreshToken> findByToken(String token);

  void deleteByUserId(UUID userId);
}
