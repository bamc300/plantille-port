package com.example.transfer.infrastructure.adapter.output.persistence.jpa;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "shipment_orders")
public class OrderJpaEntity {
	@Id
	private String id;

	private String customerReference;

	private String originCity;
	private String originAddressLine;

	private String destinationCity;
	private String destinationAddressLine;

	@Enumerated(EnumType.STRING)
	private OrderStatusEntity status;

	private Instant createdAt;
	private Instant updatedAt;

	protected OrderJpaEntity() {
	}

	public OrderJpaEntity(
			String id,
			String customerReference,
			String originCity,
			String originAddressLine,
			String destinationCity,
			String destinationAddressLine,
			OrderStatusEntity status,
			Instant createdAt,
			Instant updatedAt
	) {
		this.id = id;
		this.customerReference = customerReference;
		this.originCity = originCity;
		this.originAddressLine = originAddressLine;
		this.destinationCity = destinationCity;
		this.destinationAddressLine = destinationAddressLine;
		this.status = status;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}

	public String getId() {
		return id;
	}

	public String getCustomerReference() {
		return customerReference;
	}

	public String getOriginCity() {
		return originCity;
	}

	public String getOriginAddressLine() {
		return originAddressLine;
	}

	public String getDestinationCity() {
		return destinationCity;
	}

	public String getDestinationAddressLine() {
		return destinationAddressLine;
	}

	public OrderStatusEntity getStatus() {
		return status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}
}

