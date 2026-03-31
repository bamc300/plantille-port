package com.example.transfer.domain.exception;

import com.example.transfer.domain.model.OrderStatus;

public class InvalidStatusTransitionException extends RuntimeException {
	public InvalidStatusTransitionException(String orderId, OrderStatus current, OrderStatus next) {
		super("Invalid status transition for orderId=%s: %s -> %s".formatted(orderId, current, next));
	}
}

