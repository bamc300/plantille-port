package com.example.transfer.entrypoints.rest;

import com.example.transfer.domain.exception.InvalidStatusTransitionException;
import com.example.transfer.domain.exception.InsufficientStockException;
import com.example.transfer.domain.exception.OrderNotFoundException;
import com.example.transfer.domain.exception.SparePartNotFoundException;
import com.example.transfer.domain.exception.VehicleInactiveException;
import com.example.transfer.domain.exception.VehicleNotFoundException;
import com.example.transfer.domain.exception.WorkOrderNotFoundException;
import com.example.transfer.domain.exception.WorkOrderTypeInactiveException;
import com.example.transfer.domain.exception.WorkOrderTypeNotFoundException;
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

	@ExceptionHandler(WorkOrderNotFoundException.class)
	public ErrorResponseException handle(WorkOrderNotFoundException ex) {
		var pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		pd.setTitle("Work order not found");
		return new ErrorResponseException(HttpStatus.NOT_FOUND, pd, ex);
	}

	@ExceptionHandler(VehicleNotFoundException.class)
	public ErrorResponseException handle(VehicleNotFoundException ex) {
		var pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		pd.setTitle("Vehicle not found");
		return new ErrorResponseException(HttpStatus.NOT_FOUND, pd, ex);
	}

	@ExceptionHandler(VehicleInactiveException.class)
	public ErrorResponseException handle(VehicleInactiveException ex) {
		var pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		pd.setTitle("Vehicle inactive");
		return new ErrorResponseException(HttpStatus.CONFLICT, pd, ex);
	}

	@ExceptionHandler(WorkOrderTypeNotFoundException.class)
	public ErrorResponseException handle(WorkOrderTypeNotFoundException ex) {
		var pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		pd.setTitle("Work order type not found");
		return new ErrorResponseException(HttpStatus.NOT_FOUND, pd, ex);
	}

	@ExceptionHandler(WorkOrderTypeInactiveException.class)
	public ErrorResponseException handle(WorkOrderTypeInactiveException ex) {
		var pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		pd.setTitle("Work order type inactive");
		return new ErrorResponseException(HttpStatus.CONFLICT, pd, ex);
	}

	@ExceptionHandler(SparePartNotFoundException.class)
	public ErrorResponseException handle(SparePartNotFoundException ex) {
		var pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		pd.setTitle("Spare parts not found");
		pd.setProperty("sparePartIds", ex.sparePartIds());
		return new ErrorResponseException(HttpStatus.NOT_FOUND, pd, ex);
	}

	@ExceptionHandler(InsufficientStockException.class)
	public ErrorResponseException handle(InsufficientStockException ex) {
		var pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
		pd.setTitle("Insufficient stock");
		pd.setProperty("issues", ex.issues());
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
