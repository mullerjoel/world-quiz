/* (C)2026 */
package org.worldquiz.entities;

import lombok.Builder;
import org.worldquiz.model.Category;
import org.worldquiz.model.QuizCard;

@Builder
public record CardQuizStat(int placeId, Category category, int guessedRight, int guessedWrong) {

  public static CardQuizStat fromDto(QuizCard cardDto) {
    return new CardQuizStat(
        cardDto.getPlaceId(),
        cardDto.getCategory(),
        cardDto.getGuessedRight(),
        cardDto.getGuessedWrong());
  }

  public CardQuizStat withGuesses(int guessedRight, int guessedWrong) {
    return new CardQuizStat(placeId, category, guessedRight, guessedWrong);
  }
}
