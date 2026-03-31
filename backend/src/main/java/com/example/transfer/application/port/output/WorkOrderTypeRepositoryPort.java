package com.example.transfer.application.port.output;

import com.example.transfer.domain.model.WorkOrderType;

import java.util.List;
import java.util.Optional;

public interface WorkOrderTypeRepositoryPort {
	Optional<WorkOrderType> findById(String workOrderTypeId);
	List<WorkOrderType> findAll();
}

