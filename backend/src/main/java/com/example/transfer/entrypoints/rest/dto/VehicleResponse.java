package com.example.transfer.entrypoints.rest.dto;

import com.example.transfer.domain.model.Vehicle;

public record VehicleResponse(
		String id,
		String plate,
		boolean active
) {
	public static VehicleResponse fromDomain(Vehicle vehicle) {
		return new VehicleResponse(vehicle.id(), vehicle.plate(), vehicle.active());
	}
}

