/* (C)2026 */
package org.worldquiz.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.worldquiz.api.AuthApi;
import org.worldquiz.model.LoginRequest;
import org.worldquiz.model.RefreshTokenRequest;
import org.worldquiz.model.RegisterRequest;
import org.worldquiz.model.TokenResponse;
import org.worldquiz.service.AuthService;

@RestController
@RequiredArgsConstructor
public class AuthController implements AuthApi {
  private final AuthService authService;
  private final HttpServletRequest httpRequest;

  @Override
  public ResponseEntity<TokenResponse> refreshTokens(RefreshTokenRequest refreshTokenRequest) {
    return ResponseEntity.ok(authService.refresh(refreshTokenRequest));
  }

  @Override
  public ResponseEntity<Void> register(RegisterRequest registerRequest) {
    String frontendBaseUrl = httpRequest.getHeader("Origin");
    authService.register(registerRequest, frontendBaseUrl);
    return ResponseEntity.ok().build();
  }

  @Override
  public ResponseEntity<TokenResponse> login(LoginRequest loginRequest) {
    return ResponseEntity.ok(authService.login(loginRequest));
  }
}
