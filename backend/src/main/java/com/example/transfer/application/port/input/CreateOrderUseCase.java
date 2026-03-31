package com.example.transfer.application.port.input;

import com.example.transfer.application.usecase.command.CreateOrderCommand;
import com.example.transfer.domain.model.ShipmentOrder;

public interface CreateOrderUseCase {
	ShipmentOrder create(CreateOrderCommand command);
}

