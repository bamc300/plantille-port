package com.example.transfer.domain.model;

import java.util.Objects;

public record Vehicle(
		String id,
		String plate,
		boolean active
) {
	public Vehicle {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(plate, "plate");
		if (id.isBlank()) {
			throw new IllegalArgumentException("id must not be blank");
		}
		if (plate.isBlank()) {
			throw new IllegalArgumentException("plate must not be blank");
		}
	}
}

