/* (C)2026 */
package org.worldquiz.service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.worldquiz.entities.*;
import org.worldquiz.model.CardStats;
import org.worldquiz.model.Category;
import org.worldquiz.repository.CardStatUserRepository;

@Service
@RequiredArgsConstructor
public class StatsService {
  private final CardStatUserRepository cardStatUserRepository;
  private final PlaceService placeService;

  public List<CardStats> getCardStats(List<CardQuizStat> cardQuizStats) {
    return cardQuizStats.stream()
        .map(c -> {
          Place place = this.placeService.getPlace(c.placeId());
          return place == null
              ? null
              : new CardStats(place.name(), c.category(), c.guessedRight(), c.guessedWrong());
        })
        .filter(Objects::nonNull)
        .toList();
  }

  public void updateStats(List<CardQuizStat> cardQuizStats, User user) {
    List<CardUserStat> existingStats = cardStatUserRepository.findAllByUserid(user.id());
    record CardStatKey(int placeId, Category category) {}
    Map<CardStatKey, CardUserStat> existingMap =
        existingStats.stream()
            .collect(
                Collectors.toMap(
                    stat -> new CardStatKey(stat.placeId(), stat.category()), Function.identity()));
    List<CardUserStat> updatedStats = new ArrayList<>();
    for (CardQuizStat cardQuizStat : cardQuizStats) {
      CardStatKey key = new CardStatKey(cardQuizStat.placeId(), cardQuizStat.category());
      CardUserStat existing = existingMap.get(key);
      if (existing != null) {
        updatedStats.add(
            CardUserStat.builder()
                .id(existing.id())
                .userid(existing.userid())
                .placeId(existing.placeId())
                .category(existing.category())
                .guessedRight(existing.guessedRight() + cardQuizStat.guessedRight())
                .guessedWrong(existing.guessedWrong() + cardQuizStat.guessedWrong())
                .build());

      } else {
        updatedStats.add(
            CardUserStat.builder()
                .id(UUID.randomUUID())
                .userid(user.id())
                .placeId(cardQuizStat.placeId())
                .category(cardQuizStat.category())
                .guessedRight(cardQuizStat.guessedRight())
                .guessedWrong(cardQuizStat.guessedWrong())
                .build());
      }
    }
    cardStatUserRepository.saveAll(updatedStats);
  }
}
