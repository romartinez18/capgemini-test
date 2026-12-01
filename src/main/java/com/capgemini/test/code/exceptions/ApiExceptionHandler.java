package com.capgemini.test.code.exceptions;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.http.HttpStatus;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
  @ExceptionHandler(UserConflictException.class)
  public ResponseEntity<Map<String, Object>> conflict(UserConflictException exception) {
    return error(HttpStatus.CONFLICT, exception.getField());
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<Map<String, Object>> integrityConflict(DataIntegrityViolationException exception) {
    return error(HttpStatus.CONFLICT, "email");
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, Object>> invalid(MethodArgumentNotValidException exception) {
     FieldError field = exception.getBindingResult().getFieldErrors().stream()
                                                        .findFirst().orElse(null);
     String key = field == null ? "userName" : this.getMappedField(field.getField());
    
    return error(HttpStatus.CONFLICT, key);
  }
  
  private String getMappedField(String field) {
    switch(field) {
        case "email" -> {
            return "email";
          }
        case "rol" -> {
            return "rol";
          }
        default -> {
            return "userName";
          }
    }
  }

  @ExceptionHandler(UserNotFoundException.class)
  public ResponseEntity<Map<String, Object>> notFound(UserNotFoundException exception) {
    return ResponseEntity.notFound().build();
  }

  @ExceptionHandler(RoomNotFoundException.class)
  public ResponseEntity<Map<String, Object>> roomNotFound(RoomNotFoundException exception) {
    return ResponseEntity.notFound().build();
  }

  private ResponseEntity<Map<String, Object>> error(HttpStatus status, String field) {
    return ResponseEntity.status(status).body(Map.of("code", status.value(), "message", "error validation " + field));
  }
}
