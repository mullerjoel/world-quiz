/* (C)2026 */
package org.worldquiz.service;

import java.time.Instant;
import java.util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.worldquiz.entities.*;
import org.worldquiz.exceptions.QuizBelongsNotToUserException;
import org.worldquiz.exceptions.QuizNotFoundException;
import org.worldquiz.model.*;
import org.worldquiz.repository.QuizRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class QuizService {
  private final CardService cardService;
  private final QuizRepository quizRepository;
  private final StatsService statsService;
  private final UserService userService;

  public QuizResponse createGame(CreateQuizRequest createQuizRequest) {
    log.info(
        "Creating quiz for user {} with {} cards",
        userService.getCurrentUserId(),
        createQuizRequest.getCardCount());
    List<QuizCard> cards =
        cardService.getCards(
            createQuizRequest.getCardCount(),
            createQuizRequest.getCategories(),
            createQuizRequest.getTags());
    log.debug("Fetched {} cards for quiz {}", cards.size(), userService.getCurrentUserId());
    QuizResponse quizDto = new QuizResponse(UUID.randomUUID(), cards);
    List<CardQuizStat> cardQuizStats = cards.stream().map(CardQuizStat::fromDto).toList();
    Quiz quiz =
        new Quiz(
            quizDto.getId(), userService.getCurrentUserId(), cardQuizStats, Instant.now(), null);
    quizRepository.save(quiz);
    log.info("Quiz {} created for user {}", quiz.id(), userService.getCurrentUserId());
    return quizDto;
  }

  public QuizResultResponse finishGame(FinishQuizRequest request) {
    log.info("Finishing quiz {} for user {}", request.getId(), userService.getCurrentUserId());
    Quiz quiz =
        quizRepository
            .findById(request.getId())
            .orElseThrow(() -> {
              log.warn("Quiz not found: {}", request.getId());
              return new QuizNotFoundException("Quiz not found with the id: " + request.getId());
            });

    if (!quiz.userId().equals(userService.getCurrentUserId())) {
      log.warn(
          "User {} attempted to access quiz {} owned by {}",
          userService.getCurrentUserId(),
          quiz.id(),
          quiz.userId());

      throw new QuizBelongsNotToUserException(
          "Quiz doesn't belong to user with the id: " + quiz.id());
    }

    List<CardQuizStat> updatedCards =
        quiz.cards().stream()
            .map(existingCard -> {
              Optional<CardQuizStat> updated =
                  request.getScores().stream()
                      .filter(c -> c.getPlaceId() == existingCard.placeId())
                      .findFirst()
                      .map(c -> {
                        log.debug(
                            "Updating card {} right={}" + " wrong={}",
                            c.getPlaceId(),
                            c.getGuessedRight(),
                            c.getGuessedWrong());
                        return existingCard.withGuesses(c.getGuessedRight(), c.getGuessedWrong());
                      });
              return updated.orElse(existingCard);
            })
            .toList();

    Quiz updatedQuiz =
        new Quiz(quiz.id(), quiz.userId(), updatedCards, quiz.createdAt(), Instant.now());

    List<CardStats> stats = statsService.getCardStats(updatedCards);

    statsService.updateStats(updatedCards, userService.getCurrentUser());
    quizRepository.save(updatedQuiz);
    log.info("Quiz {} successfully finished", quiz.id());
    return new QuizResultResponse(request.getId(), stats);
  }
}
