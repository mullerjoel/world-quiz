/* (C)2026 */
package org.worldquiz.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.worldquiz.api.QuizApi;
import org.worldquiz.model.CreateQuizRequest;
import org.worldquiz.model.FinishQuizRequest;
import org.worldquiz.model.QuizResponse;
import org.worldquiz.model.QuizResultResponse;
import org.worldquiz.service.QuizService;

@RestController
@RequiredArgsConstructor
public class QuizController implements QuizApi {
  private final QuizService quizService;


  @Override
  public ResponseEntity<QuizResponse> createQuiz(CreateQuizRequest createQuizRequest) {
    return ResponseEntity.ok(quizService.createGame(createQuizRequest));
  }

  @Override
  public ResponseEntity<QuizResultResponse> finishQuiz(FinishQuizRequest finishQuizRequest) {
    return ResponseEntity.ok(quizService.finishGame(finishQuizRequest));
  }
}
