/* (C)2026 */
package org.worldquiz.entities;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
public record Quiz(
    UUID id, UUID userId, List<CardQuizStat> cards, Instant createdAt, Instant finishedAt) {}
