package com.example.transfer.infrastructure.adapter.output.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "spare_parts")
public class SparePartJpaEntity {
	@Id
	private String id;

	private String sku;

	private String name;

	private boolean active;

	private int stockQuantity;

	@Column(precision = 19, scale = 2)
	private BigDecimal averageUnitCost;

	protected SparePartJpaEntity() {
	}

	public SparePartJpaEntity(
			String id,
			String sku,
			String name,
			boolean active,
			int stockQuantity,
			BigDecimal averageUnitCost
	) {
		this.id = id;
		this.sku = sku;
		this.name = name;
		this.active = active;
		this.stockQuantity = stockQuantity;
		this.averageUnitCost = averageUnitCost;
	}

	public String getId() {
		return id;
	}

	public String getSku() {
		return sku;
	}

	public String getName() {
		return name;
	}

	public boolean isActive() {
		return active;
	}

	public int getStockQuantity() {
		return stockQuantity;
	}

	public void setStockQuantity(int stockQuantity) {
		this.stockQuantity = stockQuantity;
	}

	public BigDecimal getAverageUnitCost() {
		return averageUnitCost;
	}
}

