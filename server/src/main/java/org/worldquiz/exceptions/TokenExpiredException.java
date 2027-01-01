/* (C)2026 */
package org.worldquiz.exceptions;

public class TokenExpiredException extends RuntimeException {
  public TokenExpiredException(String message) {
    super(message);
  }
}
