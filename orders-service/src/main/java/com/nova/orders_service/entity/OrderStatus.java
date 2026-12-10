package com.nova.orders_service.entity;

import java.util.Arrays;

/**
 * Valid order status values matching the SQL Server CHECK constraint on {@code orders.status}.
 */
public enum OrderStatus {
	PENDING("pending"),
	PROCESSING("processing"),
	SHIPPED("shipped"),
	DELIVERED("delivered"),
	CANCELLED("cancelled");

	private final String value;

	OrderStatus(String value) {
		this.value = value;
	}

	public String getValue() {
		return value;
	}

	public boolean isCancellable() {
		return this == PENDING || this == PROCESSING;
	}

	public static OrderStatus fromValue(String raw) {
		if (raw == null) {
			throw new IllegalArgumentException("Order status must not be null");
		}
		return Arrays.stream(values())
				.filter(s -> s.value.equals(raw))
				.findFirst()
				.orElseThrow(() -> new IllegalArgumentException("Invalid order status: " + raw));
	}
}
