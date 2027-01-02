/* (C)2026 */
package org.worldquiz.service;

import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.worldquiz.model.Category;
import org.worldquiz.entities.Place;
import org.worldquiz.model.QuizCard;
import org.worldquiz.model.Tag;

@Service
@RequiredArgsConstructor
public class CardService {
  private final PlaceService placeService;

  public List<QuizCard> getCards(Integer numberOfCards, List<Category> categories, List<Tag> tags) {
    Objects.requireNonNull(categories);
    Objects.requireNonNull(tags);

    List<QuizCard> allCards =
        new ArrayList<>(
            categories.stream()
                .flatMap(category ->
                    this.placeService.getPlacesByTagsAndCategories(category, tags).stream()
                        .map(place -> getCard(place, category)))
                .toList());
    Collections.shuffle(allCards);

    return allCards.stream().limit(numberOfCards).toList();
  }

  private static String mergeInfos(String... infos) {
    String info = Arrays.stream(infos)
            .filter(Objects::nonNull)
            .collect(Collectors.joining(" "));
    return info.isEmpty() ? null : info;
  }

  private static QuizCard getCard(Place place, Category category) {
    return switch (category) {
      case MAP_NAME ->
          QuizCard.builder()
              .placeId(place.id())
              .category(category)
              .front(place.maps())
              .back(place.nameWithCapital())
              .infoBack(mergeInfos(place.placeInfo(), place.capitalInfo()))
              .build();
      case FLAG_NAME ->
          QuizCard.builder()
              .placeId(place.id())
              .category(category)
              .front(place.flag())
              .back(place.nameWithCapital())
              .infoBack(
                  mergeInfos(place.placeInfo(), place.capitalInfo(), place.flagInfo()))
              .build();
      case CAPITAL_NAME ->
          QuizCard.builder()
              .placeId(place.id())
              .category(category)
              .front(place.capital())
              .infoFront(place.capitalInfo())
              .back(place.name())
              .infoBack(place.placeInfo())
              .build();
      case NAME_CAPITAL ->
          QuizCard.builder()
              .placeId(place.id())
              .category(category)
              .front(place.name())
              .infoFront(place.placeInfo())
              .back(place.capital())
              .infoBack(place.capitalInfo())
              .build();
    };
  }



}
