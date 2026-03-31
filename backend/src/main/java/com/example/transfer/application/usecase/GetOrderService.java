package com.example.transfer.application.usecase;

import com.example.transfer.application.port.input.GetOrderUseCase;
import com.example.transfer.application.port.output.OrderRepositoryPort;
import com.example.transfer.domain.exception.OrderNotFoundException;
import com.example.transfer.domain.model.ShipmentOrder;

import java.util.Objects;

public class GetOrderService implements GetOrderUseCase {
	private final OrderRepositoryPort orderRepository;

	public GetOrderService(OrderRepositoryPort orderRepository) {
		this.orderRepository = Objects.requireNonNull(orderRepository, "orderRepository");
	}

	@Override
	public ShipmentOrder getById(String orderId) {
		Objects.requireNonNull(orderId, "orderId");
		return orderRepository.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
	}
}

