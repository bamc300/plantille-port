package com.example.transfer.entrypoints.rest.dto;

import com.example.transfer.domain.model.OrderStatus;
import com.example.transfer.domain.model.ShipmentOrder;

import java.time.Instant;

public record OrderResponse(
		String id,
		String customerReference,
		String originCity,
		String originAddressLine,
		String destinationCity,
		String destinationAddressLine,
		OrderStatus status,
		Instant createdAt,
		Instant updatedAt
) {
	public static OrderResponse fromDomain(ShipmentOrder order) {
		return new OrderResponse(
				order.id(),
				order.customerReference(),
				order.origin().city(),
				order.origin().addressLine(),
				order.destination().city(),
				order.destination().addressLine(),
				order.status(),
				order.createdAt(),
				order.updatedAt()
		);
	}
}

