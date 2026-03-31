package com.example.transfer.infrastructure.adapter.output.persistence.jpa;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "vehicles")
public class VehicleJpaEntity {
	@Id
	private String id;

	private String plate;

	private boolean active;

	protected VehicleJpaEntity() {
	}

	public VehicleJpaEntity(String id, String plate, boolean active) {
		this.id = id;
		this.plate = plate;
		this.active = active;
	}

	public String getId() {
		return id;
	}

	public String getPlate() {
		return plate;
	}

	public boolean isActive() {
		return active;
	}
}

