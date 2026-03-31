package com.example.transfer.application.usecase;

import com.example.transfer.application.port.input.CreateWorkOrderUseCase;
import com.example.transfer.application.usecase.command.CreateWorkOrderCommand;
import com.example.transfer.domain.exception.InsufficientStockException;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.SpringDataSparePartRepository;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.SpringDataVehicleRepository;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.SpringDataWorkOrderRepository;
import com.example.transfer.infrastructure.adapter.output.persistence.jpa.SpringDataWorkOrderTypeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class CreateWorkOrderIntegrationTest {
	@Autowired
	private CreateWorkOrderUseCase createWorkOrderUseCase;
	@Autowired
	private SpringDataVehicleRepository vehicleRepository;
	@Autowired
	private SpringDataWorkOrderTypeRepository typeRepository;
	@Autowired
	private SpringDataSparePartRepository sparePartRepository;
	@Autowired
	private SpringDataWorkOrderRepository workOrderRepository;

	@Test
	void create_when_insufficient_stock_does_not_create_work_order_and_does_not_decrement_stock() {
		var vehicle = vehicleRepository.findAll().stream().filter(v -> v.isActive()).findFirst().orElseThrow();
		var type = typeRepository.findAll().stream().filter(t -> t.isActive()).findFirst().orElseThrow();
		var part = sparePartRepository.findAll().stream().filter(p -> p.getStockQuantity() == 2).findFirst().orElseThrow();

		var initialStock = part.getStockQuantity();
		var initialCount = workOrderRepository.count();

		assertThrows(InsufficientStockException.class, () -> createWorkOrderUseCase.create(new CreateWorkOrderCommand(
				vehicle.getId(),
				type.getId(),
				java.util.List.of(new CreateWorkOrderCommand.Item(part.getId(), initialStock + 1))
		)));

		var reloaded = sparePartRepository.findById(part.getId()).orElseThrow();
		assertEquals(initialStock, reloaded.getStockQuantity());
		assertEquals(initialCount, workOrderRepository.count());
	}

	@Test
	void create_when_stock_ok_creates_work_order_with_abierya_status_and_decrements_stock() {
		var vehicle = vehicleRepository.findAll().stream().filter(v -> v.isActive()).findFirst().orElseThrow();
		var type = typeRepository.findAll().stream().filter(t -> t.isActive()).findFirst().orElseThrow();
		var part = sparePartRepository.findAll().stream().filter(p -> p.getStockQuantity() >= 1).findFirst().orElseThrow();

		var initialStock = part.getStockQuantity();

		var created = createWorkOrderUseCase.create(new CreateWorkOrderCommand(
				vehicle.getId(),
				type.getId(),
				java.util.List.of(new CreateWorkOrderCommand.Item(part.getId(), 1))
		));

		assertEquals("ABIERTA", created.status().name());
		assertTrue(created.number().matches("OT-\\d{8}-\\d{4}"));
		assertEquals("system", created.createdBy());

		var reloaded = sparePartRepository.findById(part.getId()).orElseThrow();
		assertEquals(initialStock - 1, reloaded.getStockQuantity());
	}
}

