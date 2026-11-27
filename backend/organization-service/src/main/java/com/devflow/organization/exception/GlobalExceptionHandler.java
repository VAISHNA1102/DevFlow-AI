package com.devflow.organization.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(OrganizationAlreadyExistsException.class)
	public ResponseEntity<Map<String, Object>> handleDuplicateOrganization(
			OrganizationAlreadyExistsException exception) {

		return buildErrorResponse(
				HttpStatus.CONFLICT,
				exception.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleValidationErrors(
			MethodArgumentNotValidException exception) {

		Map<String, String> validationErrors = new HashMap<>();

		exception.getBindingResult().getFieldErrors().forEach(error -> validationErrors.put(
				error.getField(),
				error.getDefaultMessage()));

		Map<String, Object> response = new HashMap<>();
		response.put("timestamp", LocalDateTime.now());
		response.put("status", HttpStatus.BAD_REQUEST.value());
		response.put("error", "Validation Failed");
		response.put("messages", validationErrors);

		return ResponseEntity.badRequest().body(response);
	}

	@ExceptionHandler(OrganizationNotFoundException.class)
	public ResponseEntity<Map<String, String>> handleOrganizationNotFound(
			OrganizationNotFoundException exception) {

		Map<String, String> error = new HashMap<>();
		error.put("message", exception.getMessage());

		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, Object>> handleIllegalArgument(
			IllegalArgumentException exception) {

		return buildErrorResponse(
				HttpStatus.CONFLICT,
				exception.getMessage());
	}

	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<Map<String, Object>> handleUserNotFound(
			UserNotFoundException exception) {

		return buildErrorResponse(
				HttpStatus.NOT_FOUND,
				exception.getMessage());
	}

	@ExceptionHandler(InvalidOrganizationMemberException.class)
	public ResponseEntity<Map<String, Object>> handleInvalidMember(
			InvalidOrganizationMemberException exception) {

		return buildErrorResponse(
				HttpStatus.FORBIDDEN,
				exception.getMessage());
	}

	private ResponseEntity<Map<String, Object>> buildErrorResponse(
			HttpStatus status,
			String message) {

		Map<String, Object> response = new HashMap<>();
		response.put("timestamp", LocalDateTime.now());
		response.put("status", status.value());
		response.put("error", status.getReasonPhrase());
		response.put("message", message);

		return ResponseEntity.status(status).body(response);
	}
}