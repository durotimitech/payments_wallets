package com.timmy.payments_wallets.exceptions;

import com.timmy.payments_wallets.daos.ErrorResponse;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(AuthenticationException.class)
  public ResponseEntity<ErrorResponse> handleAuthenticationException(AuthenticationException ex) {
    Map<String, String> errors = new LinkedHashMap<>();
    errors.put("credentials", "Email or password is incorrect");

    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ErrorResponse.builder().errors(errors).build());
  }

  @ExceptionHandler(EmailAlreadyInUseException.class)
  public ResponseEntity<ErrorResponse> handleEmailAlreadyInUse(EmailAlreadyInUseException ex) {
    Map<String, String> errors = new LinkedHashMap<>();
    errors.put("email", ex.getMessage());

    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(ErrorResponse.builder().errors(errors).build());
  }

  /** Safety net for a race where two signups pass the findByEmail check concurrently. */
  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
      DataIntegrityViolationException ex) {
    Map<String, String> errors = new LinkedHashMap<>();
    errors.put("email", "email is already in use");

    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(ErrorResponse.builder().errors(errors).build());
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
    Map<String, String> errors = new LinkedHashMap<>();
    errors.put("error", ex.getMessage());

    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ErrorResponse.builder().errors(errors).build());
  }

  @ExceptionHandler(IllegalStateException.class)
  public ResponseEntity<ErrorResponse> handleIllegalState(IllegalStateException ex) {
    Map<String, String> errors = new LinkedHashMap<>();
    errors.put("error", ex.getMessage());

    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(ErrorResponse.builder().errors(errors).build());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
    Map<String, String> errors = new LinkedHashMap<>();
    ex.getBindingResult()
        .getFieldErrors()
        .forEach(fieldError -> errors.put(fieldError.getField(), fieldError.getDefaultMessage()));

    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ErrorResponse.builder().errors(errors).build());
  }

  /** Thrown when the request body is missing entirely or isn't valid JSON, before @Valid runs. */
  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException ex) {
    Map<String, String> errors = new LinkedHashMap<>();
    errors.put("body", "a valid JSON request body is required");

    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ErrorResponse.builder().errors(errors).build());
  }
}
