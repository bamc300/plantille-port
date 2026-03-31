package com.example.transfer.application.port.input;

import com.example.transfer.domain.model.WorkOrder;

import java.util.List;

public interface ListWorkOrdersUseCase {
	List<WorkOrder> listAll();
}

