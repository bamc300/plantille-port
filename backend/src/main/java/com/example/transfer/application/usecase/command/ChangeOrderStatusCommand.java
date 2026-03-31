package com.example.transfer.application.usecase.command;

import com.example.transfer.domain.model.OrderStatus;

import java.util.Objects;

public record ChangeOrderStatusCommand(
		String orderId,
		OrderStatus nextStatus
) {
	public ChangeOrderStatusCommand {
		Objects.requireNonNull(orderId, "orderId");
		Objects.requireNonNull(nextStatus, "nextStatus");
	}
}

