package com.example.transfer.infrastructure.adapter.output.persistence.jpa;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "work_orders")
public class WorkOrderJpaEntity {
	@Id
	private String id;

	@Column(unique = true)
	private String number;

	@Enumerated(EnumType.STRING)
	private WorkOrderStatusEntity status;

	@ManyToOne(optional = false)
	@JoinColumn(name = "vehicle_id")
	private VehicleJpaEntity vehicle;

	@ManyToOne(optional = false)
	@JoinColumn(name = "work_order_type_id")
	private WorkOrderTypeJpaEntity type;

	private Instant createdAt;

	private String createdBy;

	@OneToMany(mappedBy = "workOrder", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<WorkOrderItemJpaEntity> items = new ArrayList<>();

	protected WorkOrderJpaEntity() {
	}

	public WorkOrderJpaEntity(
			String id,
			String number,
			WorkOrderStatusEntity status,
			VehicleJpaEntity vehicle,
			WorkOrderTypeJpaEntity type,
			Instant createdAt,
			String createdBy
	) {
		this.id = id;
		this.number = number;
		this.status = status;
		this.vehicle = vehicle;
		this.type = type;
		this.createdAt = createdAt;
		this.createdBy = createdBy;
	}

	public void addItem(WorkOrderItemJpaEntity item) {
		item.setWorkOrder(this);
		this.items.add(item);
	}

	public String getId() {
		return id;
	}

	public String getNumber() {
		return number;
	}

	public WorkOrderStatusEntity getStatus() {
		return status;
	}

	public VehicleJpaEntity getVehicle() {
		return vehicle;
	}

	public WorkOrderTypeJpaEntity getType() {
		return type;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public List<WorkOrderItemJpaEntity> getItems() {
		return items;
	}
}

