package com.example.transfer.entrypoints.rest.dto;

import com.example.transfer.domain.model.SparePart;

import java.math.BigDecimal;

public record SparePartResponse(
		String id,
		String sku,
		String name,
		boolean active,
		int stockQuantity,
		BigDecimal averageUnitCost
) {
	public static SparePartResponse fromDomain(SparePart sparePart) {
		return new SparePartResponse(
				sparePart.id(),
				sparePart.sku(),
				sparePart.name(),
				sparePart.active(),
				sparePart.stockQuantity(),
				sparePart.averageUnitCost()
		);
	}
}

