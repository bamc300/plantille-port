package com.example.transfer.domain.exception;

public class WorkOrderTypeNotFoundException extends RuntimeException {
	public WorkOrderTypeNotFoundException(String workOrderTypeId) {
		super("Work order type not found: workOrderTypeId=%s".formatted(workOrderTypeId));
	}
}

