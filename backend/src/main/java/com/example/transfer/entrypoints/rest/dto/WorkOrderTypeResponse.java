package com.example.transfer.entrypoints.rest.dto;

import com.example.transfer.domain.model.WorkOrderType;

public record WorkOrderTypeResponse(
		String id,
		String name,
		boolean active
) {
	public static WorkOrderTypeResponse fromDomain(WorkOrderType type) {
		return new WorkOrderTypeResponse(type.id(), type.name(), type.active());
	}
}

