package com.example.transfer.entrypoints.rest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CreateWorkOrderRequest(
		@NotBlank String vehicleId,
		@NotBlank String workOrderTypeId,
		@NotEmpty List<@Valid Item> items
) {
	public record Item(
			@NotBlank String sparePartId,
			@Min(1) int quantity
	) {
	}
}

