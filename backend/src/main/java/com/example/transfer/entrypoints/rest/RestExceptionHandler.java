package com.example.transfer.entrypoints.rest;

import com.example.transfer.domain.exception.InvalidStatusTransitionException;
import com.example.transfer.domain.exception.OrderNotFoundException;
import com.example.transfer.entrypoints.rest.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
public class RestExceptionHandler {
	@ExceptionHandler(OrderNotFoundException.class)
	public ErrorResponseException handle(OrderNotFoundException ex) {
		var pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		pd.setTitle("Order not found");
		return new ErrorResponseException(HttpStatus.NOT_FOUND, pd, ex);
	}

	@ExceptionHandler(InvalidStatusTransitionException.class)
	public ErrorResponseException handle(InvalidStatusTransitionException ex) {
		var pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		pd.setTitle("Invalid status transition");
		return new ErrorResponseException(HttpStatus.CONFLICT, pd, ex);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public org.springframework.http.ResponseEntity<ErrorResponse> handle(MethodArgumentNotValidException ex) {
		var message = ex.getBindingResult().getAllErrors().stream()
				.map(err -> {
					if (err instanceof FieldError fieldError) {
						return "%s %s".formatted(fieldError.getField(), fieldError.getDefaultMessage());
					}
					return err.getDefaultMessage();
				})
				.collect(Collectors.joining("; "));

		return org.springframework.http.ResponseEntity.badRequest()
				.body(ErrorResponse.of("VALIDATION_ERROR", message, Instant.now()));
	}
}

