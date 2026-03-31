package com.example.transfer.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

public record WorkOrderItem(
		String sparePartId,
		String sparePartSku,
		String sparePartName,
		int quantity,
		BigDecimal unitCost
) {
	public WorkOrderItem {
		Objects.requireNonNull(sparePartId, "sparePartId");
		Objects.requireNonNull(sparePartSku, "sparePartSku");
		Objects.requireNonNull(sparePartName, "sparePartName");
		Objects.requireNonNull(unitCost, "unitCost");
		if (sparePartId.isBlank()) {
			throw new IllegalArgumentException("sparePartId must not be blank");
		}
		if (sparePartSku.isBlank()) {
			throw new IllegalArgumentException("sparePartSku must not be blank");
		}
		if (sparePartName.isBlank()) {
			throw new IllegalArgumentException("sparePartName must not be blank");
		}
		if (quantity <= 0) {
			throw new IllegalArgumentException("quantity must be > 0");
		}
		if (unitCost.compareTo(BigDecimal.ZERO) < 0) {
			throw new IllegalArgumentException("unitCost must be >= 0");
		}
	}

	public BigDecimal lineTotal() {
		return unitCost.multiply(BigDecimal.valueOf(quantity));
	}
}

