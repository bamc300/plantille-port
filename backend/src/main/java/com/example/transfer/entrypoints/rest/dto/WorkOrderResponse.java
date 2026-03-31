package com.example.transfer.entrypoints.rest.dto;

import com.example.transfer.domain.model.WorkOrder;
import com.example.transfer.domain.model.WorkOrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record WorkOrderResponse(
		String id,
		String number,
		WorkOrderStatus status,
		String vehicleId,
		String vehiclePlate,
		String workOrderTypeId,
		String workOrderTypeName,
		Instant createdAt,
		String createdBy,
		BigDecimal totalCost,
		List<WorkOrderItemResponse> items
) {
	public static WorkOrderResponse fromDomain(WorkOrder workOrder) {
		return new WorkOrderResponse(
				workOrder.id(),
				workOrder.number(),
				workOrder.status(),
				workOrder.vehicleId(),
				workOrder.vehiclePlate(),
				workOrder.workOrderTypeId(),
				workOrder.workOrderTypeName(),
				workOrder.createdAt(),
				workOrder.createdBy(),
				workOrder.totalCost(),
				workOrder.items().stream().map(WorkOrderItemResponse::fromDomain).toList()
		);
	}
}

