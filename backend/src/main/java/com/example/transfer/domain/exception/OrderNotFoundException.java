package com.example.transfer.domain.exception;

public class OrderNotFoundException extends RuntimeException {
	public OrderNotFoundException(String orderId) {
		super("Order not found: orderId=%s".formatted(orderId));
	}
}

