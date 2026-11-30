package ru.fastdelivery.presentation.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException error) {
    return badRequest(error.getMessage());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiError> handleInvalidField(MethodArgumentNotValidException error) {
    var field = error.getBindingResult().getFieldError();
    return badRequest(field == null ? "Invalid request" : "Invalid field: " + field.getField());
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ApiError> handleUnreadableRequest() {
    return badRequest("Invalid JSON request");
  }

  private ResponseEntity<ApiError> badRequest(String message) {
    log.warn("Delivery calculation rejected: {}", message);
    return ResponseEntity.badRequest().body(ApiError.badRequest(message));
  }
}
