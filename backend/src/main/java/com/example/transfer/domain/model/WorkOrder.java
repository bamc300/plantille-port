package com.example.transfer.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

public record WorkOrder(
		String id,
		String number,
		WorkOrderStatus status,
		String vehicleId,
		String vehiclePlate,
		String workOrderTypeId,
		String workOrderTypeName,
		List<WorkOrderItem> items,
		Instant createdAt,
		String createdBy
) {
	public WorkOrder {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(number, "number");
		Objects.requireNonNull(status, "status");
		Objects.requireNonNull(vehicleId, "vehicleId");
		Objects.requireNonNull(vehiclePlate, "vehiclePlate");
		Objects.requireNonNull(workOrderTypeId, "workOrderTypeId");
		Objects.requireNonNull(workOrderTypeName, "workOrderTypeName");
		Objects.requireNonNull(items, "items");
		Objects.requireNonNull(createdAt, "createdAt");
		Objects.requireNonNull(createdBy, "createdBy");
		if (id.isBlank()) {
			throw new IllegalArgumentException("id must not be blank");
		}
		if (number.isBlank()) {
			throw new IllegalArgumentException("number must not be blank");
		}
		if (vehicleId.isBlank()) {
			throw new IllegalArgumentException("vehicleId must not be blank");
		}
		if (vehiclePlate.isBlank()) {
			throw new IllegalArgumentException("vehiclePlate must not be blank");
		}
		if (workOrderTypeId.isBlank()) {
			throw new IllegalArgumentException("workOrderTypeId must not be blank");
		}
		if (workOrderTypeName.isBlank()) {
			throw new IllegalArgumentException("workOrderTypeName must not be blank");
		}
		if (createdBy.isBlank()) {
			throw new IllegalArgumentException("createdBy must not be blank");
		}
	}

	public static WorkOrder create(
			String id,
			String number,
			String vehicleId,
			String vehiclePlate,
			String workOrderTypeId,
			String workOrderTypeName,
			List<WorkOrderItem> items,
			Instant createdAt,
			String createdBy
	) {
		return new WorkOrder(
				id,
				number,
				WorkOrderStatus.ABIERTA,
				vehicleId,
				vehiclePlate,
				workOrderTypeId,
				workOrderTypeName,
				List.copyOf(items),
				createdAt,
				createdBy
		);
	}

	public BigDecimal totalCost() {
		return items.stream().map(WorkOrderItem::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
	}
}

