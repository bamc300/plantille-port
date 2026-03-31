package com.example.transfer.application.port.output;

import com.example.transfer.domain.model.WorkOrder;

import java.util.List;
import java.util.Optional;

public interface WorkOrderRepositoryPort {
	WorkOrder save(WorkOrder workOrder);
	Optional<WorkOrder> findById(String workOrderId);
	List<WorkOrder> findAll();
}

