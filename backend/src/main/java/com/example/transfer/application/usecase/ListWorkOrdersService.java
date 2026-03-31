package com.example.transfer.application.usecase;

import com.example.transfer.application.port.input.ListWorkOrdersUseCase;
import com.example.transfer.application.port.output.WorkOrderRepositoryPort;
import com.example.transfer.domain.model.WorkOrder;

import java.util.List;
import java.util.Objects;

public class ListWorkOrdersService implements ListWorkOrdersUseCase {
	private final WorkOrderRepositoryPort workOrderRepository;

	public ListWorkOrdersService(WorkOrderRepositoryPort workOrderRepository) {
		this.workOrderRepository = Objects.requireNonNull(workOrderRepository, "workOrderRepository");
	}

	@Override
	public List<WorkOrder> listAll() {
		return workOrderRepository.findAll();
	}
}

