package com.example.transfer.application.port.output;

import com.example.transfer.domain.model.ShipmentOrder;

import java.util.List;
import java.util.Optional;

public interface OrderRepositoryPort {
	ShipmentOrder save(ShipmentOrder order);
	Optional<ShipmentOrder> findById(String orderId);
	List<ShipmentOrder> findAll();
}

