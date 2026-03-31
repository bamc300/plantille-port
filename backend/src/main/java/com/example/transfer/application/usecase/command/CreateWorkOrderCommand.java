package com.example.transfer.application.usecase.command;

import java.util.List;
import java.util.Objects;

public record CreateWorkOrderCommand(
		String vehicleId,
		String workOrderTypeId,
		List<Item> items
) {
	public CreateWorkOrderCommand {
		Objects.requireNonNull(vehicleId, "vehicleId");
		Objects.requireNonNull(workOrderTypeId, "workOrderTypeId");
		Objects.requireNonNull(items, "items");
		if (vehicleId.isBlank()) {
			throw new IllegalArgumentException("vehicleId must not be blank");
		}
		if (workOrderTypeId.isBlank()) {
			throw new IllegalArgumentException("workOrderTypeId must not be blank");
		}
		if (items.isEmpty()) {
			throw new IllegalArgumentException("items must not be empty");
		}
	}

	public record Item(
			String sparePartId,
			int quantity
	) {
		public Item {
			Objects.requireNonNull(sparePartId, "sparePartId");
			if (sparePartId.isBlank()) {
				throw new IllegalArgumentException("sparePartId must not be blank");
			}
			if (quantity <= 0) {
				throw new IllegalArgumentException("quantity must be > 0");
			}
		}
	}
}

