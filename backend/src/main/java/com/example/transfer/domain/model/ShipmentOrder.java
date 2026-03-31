package com.example.transfer.domain.model;

import com.example.transfer.domain.exception.InvalidStatusTransitionException;

import java.time.Instant;
import java.util.Objects;

/**
 * Entidad del dominio (reglas de negocio y consistencia).
 *
 * Puntos para entrevista:
 * - Invariantes en el constructor canónico (null/blank).
 * - Transiciones de estado validadas en un único lugar (evita "ifs" regados por capas).
 * - El dominio no conoce Spring, JPA ni DTOs.
 */
public record ShipmentOrder(
		String id,
		String customerReference,
		Location origin,
		Location destination,
		OrderStatus status,
		Instant createdAt,
		Instant updatedAt
) {
	public ShipmentOrder {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(customerReference, "customerReference");
		Objects.requireNonNull(origin, "origin");
		Objects.requireNonNull(destination, "destination");
		Objects.requireNonNull(status, "status");
		Objects.requireNonNull(createdAt, "createdAt");
		Objects.requireNonNull(updatedAt, "updatedAt");
		if (id.isBlank()) {
			throw new IllegalArgumentException("id must not be blank");
		}
		if (customerReference.isBlank()) {
			throw new IllegalArgumentException("customerReference must not be blank");
		}
	}

	public static ShipmentOrder create(String id, String customerReference, Location origin, Location destination, Instant now) {
		Objects.requireNonNull(now, "now");
		return new ShipmentOrder(id, customerReference, origin, destination, OrderStatus.CREATED, now, now);
	}

	public ShipmentOrder changeStatus(OrderStatus nextStatus, Instant now) {
		Objects.requireNonNull(nextStatus, "nextStatus");
		Objects.requireNonNull(now, "now");

		if (!isValidTransition(this.status, nextStatus)) {
			throw new InvalidStatusTransitionException(id, this.status, nextStatus);
		}
		return new ShipmentOrder(id, customerReference, origin, destination, nextStatus, createdAt, now);
	}

	private static boolean isValidTransition(OrderStatus current, OrderStatus next) {
		return switch (current) {
			case CREATED -> next == OrderStatus.PLANNED || next == OrderStatus.CANCELLED;
			case PLANNED -> next == OrderStatus.IN_TRANSIT || next == OrderStatus.CANCELLED;
			case IN_TRANSIT -> next == OrderStatus.DELIVERED;
			case DELIVERED, CANCELLED -> false;
		};
	}
}
