package com.booking.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<?> notFound(ResourceNotFoundException exception) {
		return response(HttpStatus.NOT_FOUND, exception.getMessage());
	}

	@ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class,
			IllegalArgumentException.class})
	public ResponseEntity<?> badRequest(Exception exception) {
		String message = exception instanceof MethodArgumentNotValidException validation
				? validation.getBindingResult().getFieldErrors().stream()
				.findFirst().map(error -> error.getField() + ": " + error.getDefaultMessage()).orElse("Invalid request")
				: String.valueOf(exception.getMessage());
		return response(HttpStatus.BAD_REQUEST, message);
	}

	private ResponseEntity<Map<String, Object>> response(HttpStatus status, String message) {
		return ResponseEntity.status(status).body(Map.of("timestamp", Instant.now(), "status", status.value(), "error", message));
	}
}
