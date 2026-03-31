package com.example.transfer.application.port.input;

import com.example.transfer.application.usecase.command.ChangeOrderStatusCommand;
import com.example.transfer.domain.model.ShipmentOrder;

public interface ChangeOrderStatusUseCase {
	ShipmentOrder changeStatus(ChangeOrderStatusCommand command);
}

