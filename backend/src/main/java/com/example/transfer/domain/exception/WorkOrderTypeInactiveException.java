package com.example.transfer.domain.exception;

public class WorkOrderTypeInactiveException extends RuntimeException {
	public WorkOrderTypeInactiveException(String workOrderTypeId) {
		super("Work order type is inactive: workOrderTypeId=%s".formatted(workOrderTypeId));
	}
}

