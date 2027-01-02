/* (C)2026 */
package org.worldquiz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.worldquiz.api.UserApi;
import org.worldquiz.model.UserResponse;
import org.worldquiz.service.UserService;

@RestController
@RequiredArgsConstructor
public class UserController implements UserApi {
  private final UserService userService;

  @Override
  public ResponseEntity<UserResponse> getCurrentUser() {
    return ResponseEntity.ok(userService.getMe());
  }
}
