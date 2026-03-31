package com.example.transfer.application.usecase;

import com.example.transfer.application.port.input.ListOrdersUseCase;
import com.example.transfer.application.port.output.OrderRepositoryPort;
import com.example.transfer.domain.model.ShipmentOrder;

import java.util.List;
import java.util.Objects;

public class ListOrdersService implements ListOrdersUseCase {
	private final OrderRepositoryPort orderRepository;

	public ListOrdersService(OrderRepositoryPort orderRepository) {
		this.orderRepository = Objects.requireNonNull(orderRepository, "orderRepository");
	}

	@Override
	public List<ShipmentOrder> listAll() {
		return orderRepository.findAll();
	}
}

