/* (C)2026 */
package org.worldquiz.entities;

import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document
public record User(
    @Id UUID id,
    @Indexed(unique = true) String username,
    @Indexed(unique = true) String email,
    String password,
    boolean emailConfirmed) {

  public User confirmEmail() {
    return new User(id, username, email, password, true);
  }

  public User withNewPassword(String password) {
    return new User(id, username, email, password, emailConfirmed);
  }
}
