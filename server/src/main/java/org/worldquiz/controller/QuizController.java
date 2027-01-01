/* (C)2026 */
package org.worldquiz.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.worldquiz.dto.CreateQuizRequest;
import org.worldquiz.dto.FinishQuizRequest;
import org.worldquiz.dto.QuizDto;
import org.worldquiz.dto.QuizStatDto;
import org.worldquiz.entities.User;
import org.worldquiz.service.QuizService;

@RestController
@RequestMapping("/api/quiz")
@RequiredArgsConstructor
@Slf4j
public class QuizController {
  private final QuizService quizService;

  @PostMapping("/create")
  public ResponseEntity<QuizDto> createGame(
      @RequestBody CreateQuizRequest request, @AuthenticationPrincipal User user) {
    QuizDto quiz = quizService.createGame(request, user);
    return ResponseEntity.ok(quiz);
  }

  @PostMapping("/finish")
  public ResponseEntity<QuizStatDto> finishGame(
      @RequestBody FinishQuizRequest request, @AuthenticationPrincipal User user) {
    QuizStatDto stat = quizService.finishGame(request, user);
    return ResponseEntity.ok(stat);
  }
}
