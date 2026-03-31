package com.example.transfer.infrastructure.adapter.output.persistence.jpa;

import com.example.transfer.application.port.output.WorkOrderRepositoryPort;
import com.example.transfer.domain.model.WorkOrder;
import com.example.transfer.domain.model.WorkOrderItem;
import com.example.transfer.domain.model.WorkOrderStatus;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class JpaWorkOrderRepositoryAdapter implements WorkOrderRepositoryPort {
	private final SpringDataWorkOrderRepository repository;
	private final SpringDataVehicleRepository vehicleRepository;
	private final SpringDataWorkOrderTypeRepository typeRepository;
	private final SpringDataSparePartRepository sparePartRepository;

	public JpaWorkOrderRepositoryAdapter(
			SpringDataWorkOrderRepository repository,
			SpringDataVehicleRepository vehicleRepository,
			SpringDataWorkOrderTypeRepository typeRepository,
			SpringDataSparePartRepository sparePartRepository
	) {
		this.repository = Objects.requireNonNull(repository, "repository");
		this.vehicleRepository = Objects.requireNonNull(vehicleRepository, "vehicleRepository");
		this.typeRepository = Objects.requireNonNull(typeRepository, "typeRepository");
		this.sparePartRepository = Objects.requireNonNull(sparePartRepository, "sparePartRepository");
	}

	@Override
	public WorkOrder save(WorkOrder workOrder) {
		Objects.requireNonNull(workOrder, "workOrder");

		var vehicleRef = vehicleRepository.getReferenceById(workOrder.vehicleId());
		var typeRef = typeRepository.getReferenceById(workOrder.workOrderTypeId());

		var entity = new WorkOrderJpaEntity(
				workOrder.id(),
				workOrder.number(),
				WorkOrderStatusEntity.valueOf(workOrder.status().name()),
				vehicleRef,
				typeRef,
				workOrder.createdAt(),
				workOrder.createdBy()
		);

		for (var item : workOrder.items()) {
			var partRef = sparePartRepository.getReferenceById(item.sparePartId());
			entity.addItem(new WorkOrderItemJpaEntity(UUID.randomUUID().toString(), partRef, item.quantity(), item.unitCost()));
		}

		repository.save(entity);
		return repository.findById(workOrder.id()).map(JpaWorkOrderRepositoryAdapter::toDomain).orElseThrow();
	}

	@Override
	public Optional<WorkOrder> findById(String workOrderId) {
		return repository.findById(workOrderId).map(JpaWorkOrderRepositoryAdapter::toDomain);
	}

	@Override
	public List<WorkOrder> findAll() {
		return repository.findAllByOrderByCreatedAtDesc().stream().map(JpaWorkOrderRepositoryAdapter::toDomain).toList();
	}

	private static WorkOrder toDomain(WorkOrderJpaEntity entity) {
		return new WorkOrder(
				entity.getId(),
				entity.getNumber(),
				WorkOrderStatus.valueOf(entity.getStatus().name()),
				entity.getVehicle().getId(),
				entity.getVehicle().getPlate(),
				entity.getType().getId(),
				entity.getType().getName(),
				entity.getItems().stream().map(JpaWorkOrderRepositoryAdapter::toDomainItem).toList(),
				entity.getCreatedAt(),
				entity.getCreatedBy()
		);
	}

	private static WorkOrderItem toDomainItem(WorkOrderItemJpaEntity entity) {
		var part = entity.getSparePart();
		return new WorkOrderItem(
				part.getId(),
				part.getSku(),
				part.getName(),
				entity.getQuantity(),
				entity.getUnitCost()
		);
	}
}

