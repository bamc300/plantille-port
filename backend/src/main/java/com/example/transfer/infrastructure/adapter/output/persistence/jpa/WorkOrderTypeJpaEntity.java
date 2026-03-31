package com.example.transfer.infrastructure.adapter.output.persistence.jpa;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "work_order_types")
public class WorkOrderTypeJpaEntity {
	@Id
	private String id;

	private String name;

	private boolean active;

	protected WorkOrderTypeJpaEntity() {
	}

	public WorkOrderTypeJpaEntity(String id, String name, boolean active) {
		this.id = id;
		this.name = name;
		this.active = active;
	}

	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public boolean isActive() {
		return active;
	}
}

