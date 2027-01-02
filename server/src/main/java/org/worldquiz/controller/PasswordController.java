package org.worldquiz.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.worldquiz.api.PasswordApi;
import org.worldquiz.model.ForgotPasswordRequest;
import org.worldquiz.model.ResetPasswordRequest;
import org.worldquiz.service.PasswordService;

@RestController
@RequiredArgsConstructor
public class PasswordController implements PasswordApi {
  private final HttpServletRequest httpRequest;
  private final PasswordService passwordService;

  @Override
  public ResponseEntity<Void> forgotPassword(ForgotPasswordRequest forgotPasswordRequest) {
    String frontendBaseUrl = httpRequest.getHeader("Origin");
    passwordService.forgotPassword(forgotPasswordRequest.getEmail(), frontendBaseUrl);
    return ResponseEntity.ok().build();
  }

  @Override
  public ResponseEntity<Void> resetPassword(ResetPasswordRequest resetPasswordRequest) {
    passwordService.resetPassword(resetPasswordRequest);
    return ResponseEntity.ok().build();
  }
}
