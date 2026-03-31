package com.example.transfer.infrastructure.adapter.output.persistence.jpa;

import com.example.transfer.application.port.output.WorkOrderTypeRepositoryPort;
import com.example.transfer.domain.model.WorkOrderType;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class JpaWorkOrderTypeRepositoryAdapter implements WorkOrderTypeRepositoryPort {
	private final SpringDataWorkOrderTypeRepository repository;

	public JpaWorkOrderTypeRepositoryAdapter(SpringDataWorkOrderTypeRepository repository) {
		this.repository = Objects.requireNonNull(repository, "repository");
	}

	@Override
	public Optional<WorkOrderType> findById(String workOrderTypeId) {
		return repository.findById(workOrderTypeId).map(JpaWorkOrderTypeRepositoryAdapter::toDomain);
	}

	@Override
	public List<WorkOrderType> findAll() {
		return repository.findAll().stream().map(JpaWorkOrderTypeRepositoryAdapter::toDomain).toList();
	}

	private static WorkOrderType toDomain(WorkOrderTypeJpaEntity entity) {
		return new WorkOrderType(entity.getId(), entity.getName(), entity.isActive());
	}
}

