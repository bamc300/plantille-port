package com.example.transfer.entrypoints.rest.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateOrderRequest(
		@NotBlank String customerReference,
		@NotBlank String originCity,
		@NotBlank String originAddressLine,
		@NotBlank String destinationCity,
		@NotBlank String destinationAddressLine
) {
}

