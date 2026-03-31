package com.example.transfer.domain.exception;

public class VehicleNotFoundException extends RuntimeException {
	public VehicleNotFoundException(String vehicleId) {
		super("Vehicle not found: vehicleId=%s".formatted(vehicleId));
	}
}

