package com.example.transfer.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

public record SparePart(
		String id,
		String sku,
		String name,
		boolean active,
		int stockQuantity,
		BigDecimal averageUnitCost
) {
	public SparePart {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(sku, "sku");
		Objects.requireNonNull(name, "name");
		Objects.requireNonNull(averageUnitCost, "averageUnitCost");
		if (id.isBlank()) {
			throw new IllegalArgumentException("id must not be blank");
		}
		if (sku.isBlank()) {
			throw new IllegalArgumentException("sku must not be blank");
		}
		if (name.isBlank()) {
			throw new IllegalArgumentException("name must not be blank");
		}
		if (stockQuantity < 0) {
			throw new IllegalArgumentException("stockQuantity must be >= 0");
		}
		if (averageUnitCost.compareTo(BigDecimal.ZERO) < 0) {
			throw new IllegalArgumentException("averageUnitCost must be >= 0");
		}
	}
}

