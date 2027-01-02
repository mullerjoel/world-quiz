/* (C)2026 */
package org.worldquiz.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.worldquiz.entities.CardUserStat;

public interface CardStatUserRepository extends MongoRepository<CardUserStat, UUID> {
  List<CardUserStat> findAllByUserid(UUID userid);
}
