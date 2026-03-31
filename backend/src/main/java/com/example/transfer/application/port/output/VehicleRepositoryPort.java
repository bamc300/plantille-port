package com.example.transfer.application.port.output;

import com.example.transfer.domain.model.Vehicle;

import java.util.List;
import java.util.Optional;

public interface VehicleRepositoryPort {
	Optional<Vehicle> findById(String vehicleId);
	List<Vehicle> findAll();
}

