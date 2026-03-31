package com.example.transfer.application.port.input;

import com.example.transfer.domain.model.ShipmentOrder;

public interface GetOrderUseCase {
	ShipmentOrder getById(String orderId);
}

