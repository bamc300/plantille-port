package com.example.transfer.application.port.input;

import com.example.transfer.domain.model.ShipmentOrder;

import java.util.List;

public interface ListOrdersUseCase {
	List<ShipmentOrder> listAll();
}

