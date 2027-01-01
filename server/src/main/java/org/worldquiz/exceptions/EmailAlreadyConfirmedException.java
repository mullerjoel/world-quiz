/* (C)2026 */
package org.worldquiz.exceptions;

public class EmailAlreadyConfirmedException extends RuntimeException {
  public EmailAlreadyConfirmedException(String message) {
    super(message);
  }
}
