/* (C)2026 */
package org.worldquiz.entities;

import java.util.List;
import lombok.Builder;
import org.worldquiz.model.Tag;

@Builder
public record Place(
    int id,
    String name,
    String placeInfo,
    String capital,
    String capitalInfo,
    String regionCode,
    String maps,
    String flag,
    String flagInfo,
    List<Tag> tags) {

  public static class PlaceBuilder {}

  public String nameWithCapital() {
    return this.capital() != null ? this.name() + " (" + this.capital() + ")" : this.name();
  }

}
