package com.example.transfer.domain.exception;

public class VehicleInactiveException extends RuntimeException {
	public VehicleInactiveException(String vehicleId) {
		super("Vehicle is inactive: vehicleId=%s".formatted(vehicleId));
	}
}

