package com.example.transfer.entrypoints.rest.dto;

import com.example.transfer.domain.model.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeStatusRequest(
		@NotNull OrderStatus nextStatus
) {
}

