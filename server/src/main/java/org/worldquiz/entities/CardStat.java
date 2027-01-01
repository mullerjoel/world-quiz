/* (C)2026 */
package org.worldquiz.entities;

import lombok.Builder;
import org.worldquiz.dto.CardDto;

@Builder
public record CardStat(int placeId, Category category, int guessedRight, int guessedWrong) {

  public static CardStat fromDto(CardDto cardDto) {
    return new CardStat(
        cardDto.placeId(), cardDto.category(), cardDto.guessedRight(), cardDto.guessedWrong());
  }

  public CardStat withGuesses(int guessedRight, int guessedWrong) {
    return new CardStat(placeId, category, guessedRight, guessedWrong);
  }
}
