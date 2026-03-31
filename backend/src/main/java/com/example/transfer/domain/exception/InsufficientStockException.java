package com.example.transfer.domain.exception;

import java.util.List;
import java.util.Objects;

public class InsufficientStockException extends RuntimeException {
	private final List<StockIssue> issues;

	public InsufficientStockException(List<StockIssue> issues) {
		super("Insufficient stock for spare parts");
		this.issues = List.copyOf(Objects.requireNonNull(issues, "issues"));
	}

	public List<StockIssue> issues() {
		return issues;
	}

	public record StockIssue(
			String sparePartId,
			String sku,
			int requested,
			int available
	) {
		public StockIssue {
			Objects.requireNonNull(sparePartId, "sparePartId");
			Objects.requireNonNull(sku, "sku");
		}
	}
}

