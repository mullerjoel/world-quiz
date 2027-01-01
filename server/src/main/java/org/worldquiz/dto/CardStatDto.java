/* (C)2026 */
package org.worldquiz.dto;

import org.worldquiz.entities.Category;

public record CardStatDto(
    String placeName, Category category, int guessedRight, int guessedWrong) {}
