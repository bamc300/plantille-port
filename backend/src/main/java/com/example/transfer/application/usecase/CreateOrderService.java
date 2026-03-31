package com.example.transfer.application.usecase;

import com.example.transfer.application.port.input.CreateOrderUseCase;
import com.example.transfer.application.port.output.IdGeneratorPort;
import com.example.transfer.application.port.output.OrderRepositoryPort;
import com.example.transfer.application.usecase.command.CreateOrderCommand;
import com.example.transfer.domain.model.Location;
import com.example.transfer.domain.model.ShipmentOrder;

import java.time.Clock;
import java.util.Objects;

public class CreateOrderService implements CreateOrderUseCase {
	private final OrderRepositoryPort orderRepository;
	private final IdGeneratorPort idGenerator;
	private final Clock clock;

	public CreateOrderService(OrderRepositoryPort orderRepository, IdGeneratorPort idGenerator, Clock clock) {
		this.orderRepository = Objects.requireNonNull(orderRepository, "orderRepository");
		this.idGenerator = Objects.requireNonNull(idGenerator, "idGenerator");
		this.clock = Objects.requireNonNull(clock, "clock");
	}

	@Override
	public ShipmentOrder create(CreateOrderCommand command) {
		Objects.requireNonNull(command, "command");

		var now = clock.instant();
		var order = ShipmentOrder.create(
				idGenerator.newId(),
				command.customerReference(),
				new Location(command.originCity(), command.originAddressLine()),
				new Location(command.destinationCity(), command.destinationAddressLine()),
				now
		);

		return orderRepository.save(order);
	}
}

