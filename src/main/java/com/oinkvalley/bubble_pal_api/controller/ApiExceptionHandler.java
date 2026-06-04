package com.oinkvalley.bubble_pal_api.controller;

import com.oinkvalley.bubble_pal_api.client.BoardClientException;
import com.oinkvalley.bubble_pal_api.client.EngineClientException;
import com.oinkvalley.bubble_pal_api.client.FetchClientException;
import com.oinkvalley.bubble_pal_api.dto.ApiErrorResponse;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(BoardClientException.class)
	public ResponseEntity<ApiErrorResponse> boardFailed(BoardClientException ex) {
		return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(ApiErrorResponse.of(ex.getMessage()));
	}

	@ExceptionHandler(EngineClientException.class)
	public ResponseEntity<ApiErrorResponse> engineFailed(EngineClientException ex) {
		return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(ApiErrorResponse.of(ex.getMessage()));
	}

	@ExceptionHandler(FetchClientException.class)
	public ResponseEntity<ApiErrorResponse> fetchFailed(FetchClientException ex) {
		return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(ApiErrorResponse.of(ex.getMessage()));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorResponse> validation(MethodArgumentNotValidException ex) {
		List<ApiErrorResponse.FieldError> errors = ex.getBindingResult().getFieldErrors().stream()
				.map(ApiExceptionHandler::toFieldError)
				.toList();
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.body(new ApiErrorResponse("Validation failed", errors));
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ApiErrorResponse> illegalArgument(IllegalArgumentException ex) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.body(ApiErrorResponse.of(ex.getMessage()));
	}

	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<ApiErrorResponse> responseStatus(ResponseStatusException ex) {
		String message = ex.getReason() != null ? ex.getReason() : ex.getStatusCode().toString();
		return ResponseEntity.status(ex.getStatusCode())
				.body(ApiErrorResponse.of(message));
	}

	private static ApiErrorResponse.FieldError toFieldError(FieldError fe) {
		return new ApiErrorResponse.FieldError(fe.getField(), fe.getDefaultMessage());
	}
}
