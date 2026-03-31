package com.example.transfer.application.usecase;

import com.example.transfer.application.port.input.CreateWorkOrderUseCase;
import com.example.transfer.application.port.output.CurrentUserPort;
import com.example.transfer.application.port.output.IdGeneratorPort;
import com.example.transfer.application.port.output.SparePartInventoryPort;
import com.example.transfer.application.port.output.VehicleRepositoryPort;
import com.example.transfer.application.port.output.WorkOrderNumberGeneratorPort;
import com.example.transfer.application.port.output.WorkOrderRepositoryPort;
import com.example.transfer.application.port.output.WorkOrderTypeRepositoryPort;
import com.example.transfer.application.usecase.command.CreateWorkOrderCommand;
import com.example.transfer.domain.exception.VehicleInactiveException;
import com.example.transfer.domain.exception.VehicleNotFoundException;
import com.example.transfer.domain.exception.WorkOrderTypeInactiveException;
import com.example.transfer.domain.exception.WorkOrderTypeNotFoundException;
import com.example.transfer.domain.model.WorkOrder;
import com.example.transfer.domain.model.WorkOrderItem;

import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class CreateWorkOrderService implements CreateWorkOrderUseCase {
	private final VehicleRepositoryPort vehicleRepository;
	private final WorkOrderTypeRepositoryPort workOrderTypeRepository;
	private final SparePartInventoryPort sparePartInventory;
	private final WorkOrderNumberGeneratorPort numberGenerator;
	private final WorkOrderRepositoryPort workOrderRepository;
	private final IdGeneratorPort idGenerator;
	private final CurrentUserPort currentUser;
	private final Clock clock;

	public CreateWorkOrderService(
			VehicleRepositoryPort vehicleRepository,
			WorkOrderTypeRepositoryPort workOrderTypeRepository,
			SparePartInventoryPort sparePartInventory,
			WorkOrderNumberGeneratorPort numberGenerator,
			WorkOrderRepositoryPort workOrderRepository,
			IdGeneratorPort idGenerator,
			CurrentUserPort currentUser,
			Clock clock
	) {
		this.vehicleRepository = Objects.requireNonNull(vehicleRepository, "vehicleRepository");
		this.workOrderTypeRepository = Objects.requireNonNull(workOrderTypeRepository, "workOrderTypeRepository");
		this.sparePartInventory = Objects.requireNonNull(sparePartInventory, "sparePartInventory");
		this.numberGenerator = Objects.requireNonNull(numberGenerator, "numberGenerator");
		this.workOrderRepository = Objects.requireNonNull(workOrderRepository, "workOrderRepository");
		this.idGenerator = Objects.requireNonNull(idGenerator, "idGenerator");
		this.currentUser = Objects.requireNonNull(currentUser, "currentUser");
		this.clock = Objects.requireNonNull(clock, "clock");
	}

	@Override
	@Transactional
	public WorkOrder create(CreateWorkOrderCommand command) {
		Objects.requireNonNull(command, "command");

		var vehicle = vehicleRepository.findById(command.vehicleId()).orElseThrow(() -> new VehicleNotFoundException(command.vehicleId()));
		if (!vehicle.active()) {
			throw new VehicleInactiveException(command.vehicleId());
		}

		var type = workOrderTypeRepository.findById(command.workOrderTypeId())
				.orElseThrow(() -> new WorkOrderTypeNotFoundException(command.workOrderTypeId()));
		if (!type.active()) {
			throw new WorkOrderTypeInactiveException(command.workOrderTypeId());
		}

		Map<String, Integer> quantityBySparePartId = command.items().stream()
				.collect(Collectors.toMap(CreateWorkOrderCommand.Item::sparePartId, CreateWorkOrderCommand.Item::quantity, Integer::sum));

		var reserved = sparePartInventory.reserveStock(
				quantityBySparePartId.entrySet().stream()
						.map(e -> new SparePartInventoryPort.StockReservation(e.getKey(), e.getValue()))
						.toList()
		);

		var items = reserved.stream()
				.map(r -> new WorkOrderItem(r.sparePartId(), r.sku(), r.name(), r.quantity(), r.unitCost()))
				.toList();

		var now = clock.instant();
		var number = numberGenerator.nextOtNumber(now);
		var createdBy = safeUsername(currentUser.username());

		var workOrder = WorkOrder.create(
				idGenerator.newId(),
				number,
				vehicle.id(),
				vehicle.plate(),
				type.id(),
				type.name(),
				items,
				now,
				createdBy
		);

		return workOrderRepository.save(workOrder);
	}

	private static String safeUsername(String username) {
		if (username == null) {
			return "system";
		}
		var trimmed = username.trim();
		if (trimmed.isBlank()) {
			return "system";
		}
		return trimmed;
	}
}

