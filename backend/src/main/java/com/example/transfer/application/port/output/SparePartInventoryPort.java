package com.example.transfer.application.port.output;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public interface SparePartInventoryPort {
	List<ReservedSparePart> reserveStock(List<StockReservation> reservations);

	record StockReservation(
			String sparePartId,
			int quantity
	) {
		public StockReservation {
			Objects.requireNonNull(sparePartId, "sparePartId");
			if (sparePartId.isBlank()) {
				throw new IllegalArgumentException("sparePartId must not be blank");
			}
			if (quantity <= 0) {
				throw new IllegalArgumentException("quantity must be > 0");
			}
		}
	}

	record ReservedSparePart(
			String sparePartId,
			String sku,
			String name,
			int quantity,
			BigDecimal unitCost
	) {
		public ReservedSparePart {
			Objects.requireNonNull(sparePartId, "sparePartId");
			Objects.requireNonNull(sku, "sku");
			Objects.requireNonNull(name, "name");
			Objects.requireNonNull(unitCost, "unitCost");
		}
	}
}

