package com.example.transfer.infrastructure.adapter.output.persistence.jpa;

import com.example.transfer.application.port.output.OrderRepositoryPort;
import com.example.transfer.domain.model.Location;
import com.example.transfer.domain.model.OrderStatus;
import com.example.transfer.domain.model.ShipmentOrder;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class JpaOrderRepositoryAdapter implements OrderRepositoryPort {
	private final SpringDataOrderRepository repository;

	public JpaOrderRepositoryAdapter(SpringDataOrderRepository repository) {
		this.repository = repository;
	}

	@Override
	public ShipmentOrder save(ShipmentOrder order) {
		repository.save(toEntity(order));
		return order;
	}

	@Override
	public Optional<ShipmentOrder> findById(String orderId) {
		return repository.findById(orderId).map(JpaOrderRepositoryAdapter::toDomain);
	}

	@Override
	public List<ShipmentOrder> findAll() {
		return repository.findAll().stream().map(JpaOrderRepositoryAdapter::toDomain).collect(Collectors.toList());
	}

	private static OrderJpaEntity toEntity(ShipmentOrder order) {
		return new OrderJpaEntity(
				order.id(),
				order.customerReference(),
				order.origin().city(),
				order.origin().addressLine(),
				order.destination().city(),
				order.destination().addressLine(),
				OrderStatusEntity.valueOf(order.status().name()),
				order.createdAt(),
				order.updatedAt()
		);
	}

	private static ShipmentOrder toDomain(OrderJpaEntity entity) {
		return new ShipmentOrder(
				entity.getId(),
				entity.getCustomerReference(),
				new Location(entity.getOriginCity(), entity.getOriginAddressLine()),
				new Location(entity.getDestinationCity(), entity.getDestinationAddressLine()),
				OrderStatus.valueOf(entity.getStatus().name()),
				entity.getCreatedAt(),
				entity.getUpdatedAt()
		);
	}
}

