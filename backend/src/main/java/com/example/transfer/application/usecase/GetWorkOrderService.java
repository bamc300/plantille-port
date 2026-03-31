package com.example.transfer.application.usecase;

import com.example.transfer.application.port.input.GetWorkOrderUseCase;
import com.example.transfer.application.port.output.WorkOrderRepositoryPort;
import com.example.transfer.domain.exception.WorkOrderNotFoundException;
import com.example.transfer.domain.model.WorkOrder;

import java.util.Objects;

public class GetWorkOrderService implements GetWorkOrderUseCase {
	private final WorkOrderRepositoryPort workOrderRepository;

	public GetWorkOrderService(WorkOrderRepositoryPort workOrderRepository) {
		this.workOrderRepository = Objects.requireNonNull(workOrderRepository, "workOrderRepository");
	}

	@Override
	public WorkOrder getById(String workOrderId) {
		Objects.requireNonNull(workOrderId, "workOrderId");
		return workOrderRepository.findById(workOrderId).orElseThrow(() -> new WorkOrderNotFoundException(workOrderId));
	}
}

