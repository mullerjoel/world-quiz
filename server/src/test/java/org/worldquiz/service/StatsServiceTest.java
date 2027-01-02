/* (C)2026 */
package org.worldquiz.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.worldquiz.entities.CardQuizStat;
import org.worldquiz.entities.CardUserStat;
import org.worldquiz.entities.User;
import org.worldquiz.model.Category;
import org.worldquiz.repository.CardStatUserRepository;

@ExtendWith(MockitoExtension.class)
class StatsServiceTest {

  @Mock private CardStatUserRepository cardStatUserRepository;

  @InjectMocks private StatsService statsService;

  @Captor private ArgumentCaptor<List<CardUserStat>> statsCaptor;

  @Test
  void shouldCreateNewStatsWhenNoneExist() {
    UUID userId = UUID.randomUUID();

    User user = mock(User.class);
    when(user.id()).thenReturn(userId);

    CardQuizStat stat =
        CardQuizStat.builder()
            .placeId(33)
            .category(Category.FLAG_NAME)
            .guessedRight(4)
            .guessedWrong(1)
            .build();

    when(cardStatUserRepository.findAllByUserid(userId)).thenReturn(List.of());

    statsService.updateStats(List.of(stat), user);

    verify(cardStatUserRepository).saveAll(statsCaptor.capture());

    List<CardUserStat> saved = statsCaptor.getValue();

    assertThat(saved).hasSize(1);

    CardUserStat result = saved.getFirst();

    assertThat(result.id()).isNotNull();
    assertThat(result.userid()).isEqualTo(userId);
    assertThat(result.placeId()).isEqualTo(33);
    assertThat(result.category()).isEqualTo(Category.FLAG_NAME);
    assertThat(result.guessedRight()).isEqualTo(4);
    assertThat(result.guessedWrong()).isEqualTo(1);
  }

  @Test
  void shouldUpdateExistingStats() {
    UUID userId = UUID.randomUUID();
    UUID statId = UUID.randomUUID();

    User user = mock(User.class);
    when(user.id()).thenReturn(userId);

    CardQuizStat incoming =
        CardQuizStat.builder()
            .placeId(7)
            .category(Category.CAPITAL_NAME)
            .guessedRight(3)
            .guessedWrong(2)
            .build();

    CardUserStat existing =
        CardUserStat.builder()
            .id(statId)
            .userid(userId)
            .placeId(7)
            .category(Category.CAPITAL_NAME)
            .guessedRight(10)
            .guessedWrong(1)
            .build();

    when(cardStatUserRepository.findAllByUserid(userId)).thenReturn(List.of(existing));

    statsService.updateStats(List.of(incoming), user);

    verify(cardStatUserRepository).saveAll(statsCaptor.capture());

    CardUserStat updated = statsCaptor.getValue().getFirst();

    assertThat(updated.id()).isEqualTo(statId);
    assertThat(updated.userid()).isEqualTo(userId);
    assertThat(updated.placeId()).isEqualTo(7);
    assertThat(updated.category()).isEqualTo(Category.CAPITAL_NAME);
    assertThat(updated.guessedRight()).isEqualTo(13);
    assertThat(updated.guessedWrong()).isEqualTo(3);
  }

  @Test
  void shouldMatchStatsByPlaceIdAndCategory() {
    UUID userId = UUID.randomUUID();

    User user = mock(User.class);
    when(user.id()).thenReturn(userId);

    CardQuizStat incoming =
        CardQuizStat.builder()
            .placeId(5)
            .category(Category.FLAG_NAME)
            .guessedRight(2)
            .guessedWrong(0)
            .build();

    CardUserStat existingDifferentCategory =
        CardUserStat.builder()
            .id(UUID.randomUUID())
            .userid(userId)
            .placeId(5)
            .category(Category.MAP_NAME)
            .guessedRight(8)
            .guessedWrong(1)
            .build();

    when(cardStatUserRepository.findAllByUserid(userId))
        .thenReturn(List.of(existingDifferentCategory));

    statsService.updateStats(List.of(incoming), user);

    verify(cardStatUserRepository).saveAll(statsCaptor.capture());

    CardUserStat saved = statsCaptor.getValue().getFirst();

    assertThat(saved.id()).isNotEqualTo(existingDifferentCategory.id());
    assertThat(saved.userid()).isEqualTo(userId);
    assertThat(saved.placeId()).isEqualTo(5);
    assertThat(saved.category()).isEqualTo(Category.FLAG_NAME);
    assertThat(saved.guessedRight()).isEqualTo(2);
    assertThat(saved.guessedWrong()).isZero();
  }

  @Test
  void shouldSaveMultipleUpdatedStats() {
    UUID userId = UUID.randomUUID();

    User user = mock(User.class);
    when(user.id()).thenReturn(userId);

    CardQuizStat france =
        CardQuizStat.builder()
            .placeId(1)
            .category(Category.FLAG_NAME)
            .guessedRight(1)
            .guessedWrong(0)
            .build();

    CardQuizStat japan =
        CardQuizStat.builder()
            .placeId(81)
            .category(Category.CAPITAL_NAME)
            .guessedRight(0)
            .guessedWrong(2)
            .build();

    when(cardStatUserRepository.findAllByUserid(userId)).thenReturn(List.of());

    statsService.updateStats(List.of(france, japan), user);

    verify(cardStatUserRepository).saveAll(statsCaptor.capture());

    assertThat(statsCaptor.getValue()).hasSize(2);
  }
}
