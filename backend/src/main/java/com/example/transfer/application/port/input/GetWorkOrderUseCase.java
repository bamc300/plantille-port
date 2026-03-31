package com.example.transfer.application.port.input;

import com.example.transfer.domain.model.WorkOrder;

public interface GetWorkOrderUseCase {
	WorkOrder getById(String workOrderId);
}

