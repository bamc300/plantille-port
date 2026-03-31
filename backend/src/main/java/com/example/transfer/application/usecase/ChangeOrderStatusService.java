package com.example.transfer.application.usecase;

import com.example.transfer.application.port.input.ChangeOrderStatusUseCase;
import com.example.transfer.application.port.output.OrderRepositoryPort;
import com.example.transfer.application.usecase.command.ChangeOrderStatusCommand;
import com.example.transfer.domain.exception.OrderNotFoundException;
import com.example.transfer.domain.model.ShipmentOrder;

import java.time.Clock;
import java.util.Objects;

public class ChangeOrderStatusService implements ChangeOrderStatusUseCase {
	private final OrderRepositoryPort orderRepository;
	private final Clock clock;

	public ChangeOrderStatusService(OrderRepositoryPort orderRepository, Clock clock) {
		this.orderRepository = Objects.requireNonNull(orderRepository, "orderRepository");
		this.clock = Objects.requireNonNull(clock, "clock");
	}

	@Override
	public ShipmentOrder changeStatus(ChangeOrderStatusCommand command) {
		Objects.requireNonNull(command, "command");

		var order = orderRepository.findById(command.orderId())
				.orElseThrow(() -> new OrderNotFoundException(command.orderId()));

		var updated = order.changeStatus(command.nextStatus(), clock.instant());
		return orderRepository.save(updated);
	}
}

