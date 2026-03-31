package com.example.transfer.domain.exception;

import java.util.List;
import java.util.Objects;

public class SparePartNotFoundException extends RuntimeException {
	private final List<String> sparePartIds;

	public SparePartNotFoundException(List<String> sparePartIds) {
		super("Spare parts not found: sparePartIds=%s".formatted(sparePartIds));
		this.sparePartIds = List.copyOf(Objects.requireNonNull(sparePartIds, "sparePartIds"));
	}

	public List<String> sparePartIds() {
		return sparePartIds;
	}
}

