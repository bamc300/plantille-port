package com.example.transfer.entrypoints.rest.dto;

import java.time.Instant;

public record ErrorResponse(
		String code,
		String message,
		Instant timestamp
) {
	public static ErrorResponse of(String code, String message, Instant timestamp) {
		return new ErrorResponse(code, message, timestamp);
	}
}

