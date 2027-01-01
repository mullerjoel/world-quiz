/* (C)2026 */
package org.worldquiz.dto;

import java.util.List;
import java.util.UUID;

public record QuizStatDto(UUID id, String info, List<CardStatDto> cards) {}
