package com.example.transfer.domain.exception;

public class WorkOrderNotFoundException extends RuntimeException {
	public WorkOrderNotFoundException(String workOrderId) {
		super("Work order not found: workOrderId=%s".formatted(workOrderId));
	}
}

