/* (C)2026 */
package org.worldquiz.entities;

import lombok.Builder;
import org.worldquiz.model.Category;
import org.worldquiz.model.QuizCard;

@Builder
public record CardStat(int placeId, Category category, int guessedRight, int guessedWrong) {

  public static CardStat fromDto(QuizCard cardDto) {
    return new CardStat(
        cardDto.getPlaceId(),
        cardDto.getCategory(),
        cardDto.getGuessedRight(),
        cardDto.getGuessedWrong());
  }

  public CardStat withGuesses(int guessedRight, int guessedWrong) {
    return new CardStat(placeId, category, guessedRight, guessedWrong);
  }
}
