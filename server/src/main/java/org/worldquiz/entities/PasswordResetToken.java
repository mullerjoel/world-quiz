/* (C)2026 */
package org.worldquiz.entities;

import java.time.Instant;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
public record PasswordResetToken(
    @Id UUID id,
    @Indexed(unique = true) UUID userId,
    String token,
    Instant expiresAt,
    Instant createdAt) {}
