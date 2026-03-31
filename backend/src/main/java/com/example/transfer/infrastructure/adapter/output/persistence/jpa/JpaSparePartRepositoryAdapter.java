package com.example.transfer.infrastructure.adapter.output.persistence.jpa;

import com.example.transfer.application.port.output.SparePartRepositoryPort;
import com.example.transfer.domain.model.SparePart;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class JpaSparePartRepositoryAdapter implements SparePartRepositoryPort {
	private final SpringDataSparePartRepository repository;

	public JpaSparePartRepositoryAdapter(SpringDataSparePartRepository repository) {
		this.repository = Objects.requireNonNull(repository, "repository");
	}

	@Override
	public Optional<SparePart> findById(String sparePartId) {
		return repository.findById(sparePartId).map(JpaSparePartRepositoryAdapter::toDomain);
	}

	@Override
	public List<SparePart> findAll() {
		return repository.findAll().stream().map(JpaSparePartRepositoryAdapter::toDomain).toList();
	}

	private static SparePart toDomain(SparePartJpaEntity entity) {
		return new SparePart(
				entity.getId(),
				entity.getSku(),
				entity.getName(),
				entity.isActive(),
				entity.getStockQuantity(),
				entity.getAverageUnitCost()
		);
	}
}

