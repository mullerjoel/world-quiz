package org.worldquiz.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.worldquiz.api.EmailVerificationApi;
import org.worldquiz.model.ResendVerificationRequest;
import org.worldquiz.model.VerifyEmailRequest;
import org.worldquiz.service.AuthService;

@RestController
@RequiredArgsConstructor
public class EmailVerificationController implements EmailVerificationApi {
    private final AuthService authService;
    private final HttpServletRequest httpRequest;

    @Override
    public ResponseEntity<Void> resendVerification(ResendVerificationRequest resendVerificationRequest) {
        String frontendBaseUrl = httpRequest.getHeader("Origin");
        authService.resendVerification(resendVerificationRequest.getEmail(), frontendBaseUrl);
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> verifyEmail(VerifyEmailRequest verifyEmailRequest) {
authService.verifyEmail(verifyEmailRequest);
return ResponseEntity.ok().build();
    }
}
