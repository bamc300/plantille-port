package com.example.transfer.infrastructure.adapter.output.persistence.jpa;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "work_order_daily_sequences")
public class WorkOrderDailySequenceJpaEntity {
	@Id
	private LocalDate date;

	private int lastValue;

	protected WorkOrderDailySequenceJpaEntity() {
	}

	public WorkOrderDailySequenceJpaEntity(LocalDate date, int lastValue) {
		this.date = date;
		this.lastValue = lastValue;
	}

	public LocalDate getDate() {
		return date;
	}

	public int getLastValue() {
		return lastValue;
	}

	public void setLastValue(int lastValue) {
		this.lastValue = lastValue;
	}
}

