package com.example.transfer.infrastructure.adapter.output.persistence.inmemory;

import com.example.transfer.application.port.output.OrderRepositoryPort;
import com.example.transfer.domain.model.ShipmentOrder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryOrderRepositoryAdapter implements OrderRepositoryPort {
	private final ConcurrentHashMap<String, ShipmentOrder> storage = new ConcurrentHashMap<>();

	@Override
	public ShipmentOrder save(ShipmentOrder order) {
		storage.put(order.id(), order);
		return order;
	}

	@Override
	public Optional<ShipmentOrder> findById(String orderId) {
		return Optional.ofNullable(storage.get(orderId));
	}

	@Override
	public List<ShipmentOrder> findAll() {
		var result = new ArrayList<>(storage.values());
		result.sort(Comparator.comparing(ShipmentOrder::createdAt).reversed());
		return result;
	}
}

