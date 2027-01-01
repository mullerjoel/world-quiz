/* (C)2026 */
package org.worldquiz.repository;

import java.util.UUID;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.worldquiz.entities.Quiz;

public interface QuizRepository extends MongoRepository<Quiz, UUID> {}
