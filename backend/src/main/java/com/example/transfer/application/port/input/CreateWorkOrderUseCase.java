package com.example.transfer.application.port.input;

import com.example.transfer.application.usecase.command.CreateWorkOrderCommand;
import com.example.transfer.domain.model.WorkOrder;

public interface CreateWorkOrderUseCase {
	WorkOrder create(CreateWorkOrderCommand command);
}

