package com.example.transfer.domain.model;

import java.util.Objects;

public record Location(
		String city,
		String addressLine
) {
	public Location {
		Objects.requireNonNull(city, "city");
		Objects.requireNonNull(addressLine, "addressLine");
		if (city.isBlank()) {
			throw new IllegalArgumentException("city must not be blank");
		}
		if (addressLine.isBlank()) {
			throw new IllegalArgumentException("addressLine must not be blank");
		}
	}
}

