package com.example.transfer.application.usecase;

import com.example.transfer.application.usecase.command.CreateOrderCommand;
import com.example.transfer.infrastructure.adapter.output.persistence.inmemory.InMemoryOrderRepositoryAdapter;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class CreateOrderServiceTest {
	@Test
	void create_persists_order_with_created_status() {
		var repo = new InMemoryOrderRepositoryAdapter();
		var fixedClock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
		var service = new CreateOrderService(repo, () -> "order-1", fixedClock);

		var created = service.create(new CreateOrderCommand(
				"REF-123",
				"Bogotá",
				"Calle 100",
				"Medellín",
				"Cra 50"
		));

		assertEquals("order-1", created.id());
		assertEquals("REF-123", created.customerReference());
		assertEquals("Bogotá", created.origin().city());
		assertEquals("Medellín", created.destination().city());
		assertEquals(com.example.transfer.domain.model.OrderStatus.CREATED, created.status());
		assertNotNull(repo.findById("order-1").orElse(null));
	}
}

