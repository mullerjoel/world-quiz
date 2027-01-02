/* (C)2026 */
package org.worldquiz.entities;

import java.util.UUID;
import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.worldquiz.model.Category;

@Builder
@Document
public record CardStatUser(
    @Id UUID id, UUID userid, int placeId, Category category, int guessedRight, int guessedWrong) {}
