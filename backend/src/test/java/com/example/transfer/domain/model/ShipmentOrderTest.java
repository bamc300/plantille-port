package com.example.transfer.domain.model;

import com.example.transfer.domain.exception.InvalidStatusTransitionException;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShipmentOrderTest {
	@Test
	void changeStatus_allows_valid_transition() {
		var now = Instant.parse("2026-01-01T00:00:00Z");
		var later = now.plusSeconds(60);
		var order = ShipmentOrder.create(
				"order-1",
				"REF-001",
				new Location("Bogotá", "Calle 1"),
				new Location("Cali", "Calle 2"),
				now
		);

		var planned = order.changeStatus(OrderStatus.PLANNED, later);

		assertEquals(OrderStatus.PLANNED, planned.status());
		assertEquals(later, planned.updatedAt());
		assertEquals(now, planned.createdAt());
	}

	@Test
	void changeStatus_rejects_invalid_transition() {
		var now = Instant.parse("2026-01-01T00:00:00Z");
		var order = ShipmentOrder.create(
				"order-1",
				"REF-001",
				new Location("Bogotá", "Calle 1"),
				new Location("Cali", "Calle 2"),
				now
		);

		assertThrows(InvalidStatusTransitionException.class, () -> order.changeStatus(OrderStatus.DELIVERED, now.plusSeconds(1)));
	}
}

