package com.example.transfer.domain.model;

import java.util.Objects;

public record WorkOrderType(
		String id,
		String name,
		boolean active
) {
	public WorkOrderType {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(name, "name");
		if (id.isBlank()) {
			throw new IllegalArgumentException("id must not be blank");
		}
		if (name.isBlank()) {
			throw new IllegalArgumentException("name must not be blank");
		}
	}
}

