package com.nova.orders_service.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA entity representing a customer order in the {@code orders} table.
 */
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Order {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "order_id")
	private Integer orderId;

	@Column(name = "order_reference", nullable = false, unique = true, length = 20)
	private String orderReference;

	@Column(name = "customer_id", nullable = false)
	private Integer customerId;

	@Column(name = "address_id", nullable = false)
	private Integer addressId;

	@Column(name = "subtotal", nullable = false, precision = 10, scale = 2)
	private BigDecimal subtotal = BigDecimal.ZERO;

	// Computed PERSISTED columns in SQL Server; read-only from JPA's perspective.
	@Column(name = "shipping_fee", insertable = false, updatable = false, precision = 10, scale = 2)
	private BigDecimal shippingFee;

	@Column(name = "total", insertable = false, updatable = false, precision = 10, scale = 2)
	private BigDecimal total;

	@Column(name = "status", nullable = false, length = 20)
	private String status = "pending";

	@Column(name = "updated_by")
	private Integer updatedBy;

	// Populated automatically by SQL Server GETDATE().
	@Column(name = "created_at", insertable = false, updatable = false)
	private LocalDateTime createdAt;

	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<OrderItem> items = new ArrayList<>();

	public void addItem(OrderItem item) {
		items.add(item);
		item.setOrder(this);
	}
}
