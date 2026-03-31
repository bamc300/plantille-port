package com.example.transfer.infrastructure.adapter.output.persistence.jpa;

import com.example.transfer.application.port.output.VehicleRepositoryPort;
import com.example.transfer.domain.model.Vehicle;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class JpaVehicleRepositoryAdapter implements VehicleRepositoryPort {
	private final SpringDataVehicleRepository repository;

	public JpaVehicleRepositoryAdapter(SpringDataVehicleRepository repository) {
		this.repository = Objects.requireNonNull(repository, "repository");
	}

	@Override
	public Optional<Vehicle> findById(String vehicleId) {
		return repository.findById(vehicleId).map(JpaVehicleRepositoryAdapter::toDomain);
	}

	@Override
	public List<Vehicle> findAll() {
		return repository.findAll().stream().map(JpaVehicleRepositoryAdapter::toDomain).toList();
	}

	private static Vehicle toDomain(VehicleJpaEntity entity) {
		return new Vehicle(entity.getId(), entity.getPlate(), entity.isActive());
	}
}

