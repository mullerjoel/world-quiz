/* (C)2026 */
package org.worldquiz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.worldquiz.dto.UserDto;
import org.worldquiz.entities.User;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
  @GetMapping("/me")
  public ResponseEntity<UserDto> createGame(@AuthenticationPrincipal User user) {
    UserDto response = new UserDto(user.username(), user.email(), user.emailConfirmed());
    return ResponseEntity.ok(response);
  }
}
