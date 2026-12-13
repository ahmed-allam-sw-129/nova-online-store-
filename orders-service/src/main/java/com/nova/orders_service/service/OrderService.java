package com.nova.orders_service.service;

import com.nova.orders_service.client.PaymentClient;
import com.nova.orders_service.client.ProductClient;
import com.nova.orders_service.client.dto.PaymentRequest;
import com.nova.orders_service.client.dto.PaymentResponse;
import com.nova.orders_service.client.dto.ProductDto;
import com.nova.orders_service.dto.CreateOrderRequest;
import com.nova.orders_service.dto.OrderItemRequest;
import com.nova.orders_service.dto.OrderItemResponse;
import com.nova.orders_service.dto.OrderResponse;
import com.nova.orders_service.entity.Order;
import com.nova.orders_service.entity.OrderItem;
import com.nova.orders_service.entity.OrderStatus;
import com.nova.orders_service.exception.BadRequestException;
import com.nova.orders_service.exception.ConflictException;
import com.nova.orders_service.exception.ExternalServiceException;
import com.nova.orders_service.exception.ForbiddenException;
import com.nova.orders_service.exception.ResourceNotFoundException;
import com.nova.orders_service.repository.OrderRepository;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@Service
@RequiredArgsConstructor
public class OrderService {

	private final OrderRepository orderRepository;
	private final ProductClient productClient;
	private final PaymentClient paymentClient;
	private final EntityManager entityManager;
	private final TransactionTemplate transactionTemplate;

	public OrderResponse createOrder(Integer customerId, CreateOrderRequest request) {
		Map<Integer, Integer> mergedQuantities = mergeItemQuantities(request.getItems());

		List<ProductDto> fetchedProducts = new ArrayList<>();
		for (Map.Entry<Integer, Integer> entry : mergedQuantities.entrySet()) {
			ProductDto product = productClient.getProduct(entry.getKey());
			if (Boolean.FALSE.equals(product.getIsActive())) {
				throw new ConflictException("Product is inactive: " + product.getProductName());
			}
			if (product.getStock() == null || product.getStock() < entry.getValue()) {
				throw new ConflictException(
						"Insufficient stock for product " + product.getProductName()
								+ " (requested: " + entry.getValue()
								+ ", available: " + (product.getStock() == null ? 0 : product.getStock()) + ")"
				);
			}
			fetchedProducts.add(product);
		}

		List<Map.Entry<Integer, Integer>> deductedItems = new ArrayList<>();
		try {
			for (Map.Entry<Integer, Integer> entry : mergedQuantities.entrySet()) {
				productClient.adjustStock(entry.getKey(), -entry.getValue());
				deductedItems.add(entry);
			}
		} catch (RuntimeException ex) {
			restoreStockEntries(deductedItems);
			throw ex;
		}

		Order pendingOrder;
		try {
			pendingOrder = persistPendingOrder(customerId, request.getAddressId(), fetchedProducts, mergedQuantities);
		} catch (RuntimeException ex) {
			restoreStockEntries(deductedItems);
			throw ex;
		}

		PaymentResponse paymentResponse;
		try {
			paymentResponse = paymentClient.processPayment(
					new PaymentRequest(
							pendingOrder.getOrderId(),
							pendingOrder.getTotal(),
							request.getEffectivePaymentMethod()
					)
			);
		} catch (RuntimeException ex) {
			restoreStockEntries(deductedItems);
			updateOrderStatusInternal(pendingOrder.getOrderId(), OrderStatus.CANCELLED.getValue());
			throw new ExternalServiceException("Payment processing failed: " + ex.getMessage());
		}

		if ("paid".equalsIgnoreCase(paymentResponse.getPaymentStatus())) {
			Order processed = updateOrderStatusInternal(pendingOrder.getOrderId(), OrderStatus.PROCESSING.getValue());
			return toOrderResponse(processed);
		}

		if ("pending".equalsIgnoreCase(paymentResponse.getPaymentStatus())) {

			Order stillPending = updateOrderStatusInternal(pendingOrder.getOrderId(), OrderStatus.PENDING.getValue());
			return toOrderResponse(stillPending);
		}

		restoreStockEntries(deductedItems);
		Order cancelled = updateOrderStatusInternal(pendingOrder.getOrderId(), OrderStatus.CANCELLED.getValue());
		return toOrderResponse(cancelled);
	}

	@Transactional(readOnly = true)
	public List<OrderResponse> getAllOrders() {
		return orderRepository.findAllByOrderByCreatedAtDesc().stream()
				.map(this::toOrderResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public List<OrderResponse> getOrdersByCustomer(Integer customerId) {
		return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
				.map(this::toOrderResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public OrderResponse getOrderById(Integer orderId, Integer requesterId, boolean isAdmin) {
		Order order = findOrderOrThrow(orderId);
		if (!isAdmin && !order.getCustomerId().equals(requesterId)) {
			throw new ForbiddenException("You are not allowed to view this order");
		}
		return toOrderResponse(order);
	}

	@Transactional
	public OrderResponse updateOrderStatus(Integer orderId, Integer adminId, String rawStatus) {
		OrderStatus targetStatus;
		try {
			targetStatus = OrderStatus.fromValue(rawStatus);
		} catch (IllegalArgumentException ex) {
			throw new BadRequestException(ex.getMessage());
		}

		Order order = findOrderOrThrow(orderId);
		OrderStatus currentStatus = OrderStatus.fromValue(order.getStatus());

		if (currentStatus == OrderStatus.CANCELLED && targetStatus != OrderStatus.CANCELLED) {
			throw new ConflictException("Cannot change status of a cancelled order");
		}
		if (currentStatus == OrderStatus.DELIVERED && targetStatus != OrderStatus.DELIVERED) {
			throw new ConflictException("Cannot change status of a delivered order");
		}

		if (targetStatus == OrderStatus.CANCELLED && currentStatus != OrderStatus.CANCELLED) {
			if (!currentStatus.isCancellable()) {
				throw new ConflictException("Cannot cancel an order that is already " + currentStatus.getValue());
			}
			restoreOrderStock(order);
		}

		order.setStatus(targetStatus.getValue());
		order.setUpdatedBy(adminId);
		Order saved = orderRepository.saveAndFlush(order);
		return toOrderResponse(saved);
	}

	@Transactional
	public OrderResponse cancelOrder(Integer orderId, Integer requesterId, boolean isAdmin) {
		Order order = findOrderOrThrow(orderId);
		if (!isAdmin && !order.getCustomerId().equals(requesterId)) {
			throw new ForbiddenException("You are not allowed to cancel this order");
		}

		OrderStatus currentStatus = OrderStatus.fromValue(order.getStatus());
		if (!currentStatus.isCancellable()) {
			throw new ConflictException(
					"Order cannot be cancelled because its status is '" + currentStatus.getValue() + "'"
			);
		}

		restoreOrderStock(order);
		order.setStatus(OrderStatus.CANCELLED.getValue());
		if (isAdmin) {
			order.setUpdatedBy(requesterId);
		}
		Order saved = orderRepository.saveAndFlush(order);
		return toOrderResponse(saved);
	}

	@Transactional
	public void cancelAfterRefund(Integer orderId, Integer adminId) {
		Order order = findOrderOrThrow(orderId);
		OrderStatus currentStatus = OrderStatus.fromValue(order.getStatus());
		if (!currentStatus.isCancellable()) {
			return;
		}
		restoreOrderStock(order);
		order.setStatus(OrderStatus.CANCELLED.getValue());
		order.setUpdatedBy(adminId);
		orderRepository.saveAndFlush(order);
	}

	private Order persistPendingOrder(
			Integer customerId,
			Integer addressId,
			List<ProductDto> products,
			Map<Integer, Integer> quantities
	) {
		return transactionTemplate.execute(status -> {
			Order order = new Order();
			order.setOrderReference(generateOrderReference());
			order.setCustomerId(customerId);
			order.setAddressId(addressId);
			order.setStatus(OrderStatus.PENDING.getValue());

			BigDecimal subtotal = BigDecimal.ZERO;
			for (ProductDto product : products) {
				int qty = quantities.get(product.getProductId());
				BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(qty));
				subtotal = subtotal.add(lineTotal);

				OrderItem item = new OrderItem();
				item.setProductId(product.getProductId());
				item.setProductName(product.getProductName());
				item.setUnitPrice(product.getPrice());
				item.setQuantity(qty);
				order.addItem(item);
			}
			order.setSubtotal(subtotal);

			Order saved = orderRepository.saveAndFlush(order);

			entityManager.refresh(saved);
			saved.getItems().size();
			return saved;
		});
	}

	private Order updateOrderStatusInternal(Integer orderId, String newStatus) {
		return transactionTemplate.execute(status -> {
			Order order = findOrderOrThrow(orderId);
			order.setStatus(newStatus);
			return orderRepository.saveAndFlush(order);
		});
	}

	private Order findOrderOrThrow(Integer orderId) {
		return orderRepository.findWithItemsByOrderId(orderId)
				.orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
	}

	private Map<Integer, Integer> mergeItemQuantities(List<OrderItemRequest> items) {
		Map<Integer, Integer> merged = new LinkedHashMap<>();
		for (OrderItemRequest item : items) {
			merged.merge(item.getProductId(), item.getQuantity(), Integer::sum);
		}
		return merged;
	}

	private void restoreStockEntries(List<Map.Entry<Integer, Integer>> entries) {
		for (Map.Entry<Integer, Integer> entry : entries) {
			try {
				productClient.adjustStock(entry.getKey(), entry.getValue());
			} catch (RuntimeException ignored) {

			}
		}
	}

	private void restoreOrderStock(Order order) {
		for (OrderItem item : order.getItems()) {
			productClient.adjustStock(item.getProductId(), item.getQuantity());
		}
	}

	private String generateOrderReference() {
		String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
		return "NOVA-" + suffix;
	}

	private OrderResponse toOrderResponse(Order order) {
		List<OrderItemResponse> itemResponses = order.getItems().stream()
				.map(item -> OrderItemResponse.builder()
						.orderItemId(item.getOrderItemId())
						.productId(item.getProductId())
						.productName(item.getProductName())
						.unitPrice(item.getUnitPrice())
						.quantity(item.getQuantity())
						.build())
				.toList();

		return OrderResponse.builder()
				.orderId(order.getOrderId())
				.orderReference(order.getOrderReference())
				.customerId(order.getCustomerId())
				.addressId(order.getAddressId())
				.subtotal(order.getSubtotal())
				.shippingFee(order.getShippingFee())
				.total(order.getTotal())
				.status(order.getStatus())
				.updatedBy(order.getUpdatedBy())
				.createdAt(order.getCreatedAt())
				.items(itemResponses)
				.build();
	}
}
