/* (C)2026 */
package org.worldquiz.dto;

public record ResetPasswordRequest(String token, String newPassword) {}
