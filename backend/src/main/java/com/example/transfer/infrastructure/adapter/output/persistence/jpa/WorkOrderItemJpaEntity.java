package com.example.transfer.infrastructure.adapter.output.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "work_order_items")
public class WorkOrderItemJpaEntity {
	@Id
	private String id;

	@ManyToOne(optional = false)
	@JoinColumn(name = "work_order_id")
	private WorkOrderJpaEntity workOrder;

	@ManyToOne(optional = false)
	@JoinColumn(name = "spare_part_id")
	private SparePartJpaEntity sparePart;

	private int quantity;

	@Column(precision = 19, scale = 2)
	private BigDecimal unitCost;

	protected WorkOrderItemJpaEntity() {
	}

	public WorkOrderItemJpaEntity(String id, SparePartJpaEntity sparePart, int quantity, BigDecimal unitCost) {
		this.id = id;
		this.sparePart = sparePart;
		this.quantity = quantity;
		this.unitCost = unitCost;
	}

	public void setWorkOrder(WorkOrderJpaEntity workOrder) {
		this.workOrder = workOrder;
	}

	public String getId() {
		return id;
	}

	public WorkOrderJpaEntity getWorkOrder() {
		return workOrder;
	}

	public SparePartJpaEntity getSparePart() {
		return sparePart;
	}

	public int getQuantity() {
		return quantity;
	}

	public BigDecimal getUnitCost() {
		return unitCost;
	}
}

