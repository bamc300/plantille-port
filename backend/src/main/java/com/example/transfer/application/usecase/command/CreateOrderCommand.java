package com.example.transfer.application.usecase.command;

import java.util.Objects;

public record CreateOrderCommand(
		String customerReference,
		String originCity,
		String originAddressLine,
		String destinationCity,
		String destinationAddressLine
) {
	public CreateOrderCommand {
		Objects.requireNonNull(customerReference, "customerReference");
		Objects.requireNonNull(originCity, "originCity");
		Objects.requireNonNull(originAddressLine, "originAddressLine");
		Objects.requireNonNull(destinationCity, "destinationCity");
		Objects.requireNonNull(destinationAddressLine, "destinationAddressLine");
	}
}

