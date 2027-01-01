/* (C)2026 */
package org.worldquiz.exceptions;

public class QuizBelongsNotToUserException extends RuntimeException {
  public QuizBelongsNotToUserException(String message) {
    super(message);
  }
}
