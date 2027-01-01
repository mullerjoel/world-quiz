/* (C)2026 */
package org.worldquiz.exceptions;

public class TooManyMailsSentException extends RuntimeException {
  public TooManyMailsSentException(String message) {
    super(message);
  }
}
