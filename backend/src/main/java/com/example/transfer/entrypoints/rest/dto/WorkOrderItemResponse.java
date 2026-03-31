package com.example.transfer.entrypoints.rest.dto;

import com.example.transfer.domain.model.WorkOrderItem;

import java.math.BigDecimal;

public record WorkOrderItemResponse(
		String sparePartId,
		String sparePartSku,
		String sparePartName,
		int quantity,
		BigDecimal unitCost,
		BigDecimal lineTotal
) {
	public static WorkOrderItemResponse fromDomain(WorkOrderItem item) {
		return new WorkOrderItemResponse(
				item.sparePartId(),
				item.sparePartSku(),
				item.sparePartName(),
				item.quantity(),
				item.unitCost(),
				item.lineTotal()
		);
	}
}

