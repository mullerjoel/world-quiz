/* (C)2026 */
package org.worldquiz.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.worldquiz.entities.Category;
import org.worldquiz.entities.Tag;

public record CreateQuizRequest(
    @NotNull @NotEmpty List<Category> categories,
    @NotNull @NotEmpty List<Tag> tags,
    @NotNull @Min(1) @Max(10000) Integer number) {}
