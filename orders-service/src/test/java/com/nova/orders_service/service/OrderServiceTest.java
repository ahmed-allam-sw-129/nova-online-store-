package com.nova.orders_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.nova.orders_service.client.PaymentClient;
import com.nova.orders_service.client.ProductClient;
import com.nova.orders_service.client.dto.PaymentRequest;
import com.nova.orders_service.client.dto.PaymentResponse;
import com.nova.orders_service.client.dto.ProductDto;
import com.nova.orders_service.dto.CreateOrderRequest;
import com.nova.orders_service.dto.OrderItemRequest;
import com.nova.orders_service.dto.OrderResponse;
import com.nova.orders_service.entity.Order;
import com.nova.orders_service.exception.ConflictException;
import com.nova.orders_service.exception.ExternalServiceException;
import com.nova.orders_service.exception.ForbiddenException;
import com.nova.orders_service.repository.OrderRepository;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

	@Mock
	private OrderRepository orderRepository;

	@Mock
	private ProductClient productClient;

	@Mock
	private PaymentClient paymentClient;

	@Mock
	private EntityManager entityManager;

	@Mock
	private TransactionTemplate transactionTemplate;

	private OrderService orderService;
	private final Map<Integer, Order> savedOrders = new HashMap<>();

	@BeforeEach
	void setUp() {
		orderService = new OrderService(
				orderRepository,
				productClient,
				paymentClient,
				entityManager,
				transactionTemplate
		);
		lenient().when(transactionTemplate.execute(any())).thenAnswer(invocation -> {
			TransactionCallback<?> callback = invocation.getArgument(0);
			return callback.doInTransaction((TransactionStatus) null);
		});
		lenient().when(orderRepository.saveAndFlush(any(Order.class))).thenAnswer(invocation -> {
			Order order = invocation.getArgument(0);
			if (order.getOrderId() == null) {
				order.setOrderId(42);
				applyComputedColumns(order);
			}
			savedOrders.put(order.getOrderId(), order);
			return order;
		});
		lenient().when(orderRepository.findWithItemsByOrderId(anyInt()))
				.thenAnswer(invocation -> Optional.ofNullable(savedOrders.get(invocation.getArgument(0))));
	}

	@Test
	void createOrderChargesShippingBelowThresholdAndMovesToProcessingWhenPaid() {
		when(productClient.getProduct(1)).thenReturn(product(1, "Wireless Mouse", "25.00", 50));
		when(paymentClient.processPayment(any())).thenReturn(new PaymentResponse(1001, "paid"));

		OrderResponse response = orderService.createOrder(7, request(3, 1, 2, "card"));

		assertThat(response.getStatus()).isEqualTo("processing");
		assertThat(response.getCustomerId()).isEqualTo(7);
		assertThat(response.getSubtotal()).isEqualByComparingTo("50.00");
		assertThat(response.getShippingFee()).isEqualByComparingTo("5.00");
		assertThat(response.getTotal()).isEqualByComparingTo("55.00");
		assertThat(response.getItems()).hasSize(1);
		assertThat(response.getItems().get(0).getQuantity()).isEqualTo(2);
		assertThat(response.getOrderReference()).startsWith("NOVA-");

		ArgumentCaptor<PaymentRequest> paymentCaptor = ArgumentCaptor.forClass(PaymentRequest.class);
		verify(paymentClient).processPayment(paymentCaptor.capture());
		assertThat(paymentCaptor.getValue().getAmount()).isEqualByComparingTo("55.00");
		assertThat(paymentCaptor.getValue().getMethod()).isEqualTo("card");
		verify(productClient).adjustStock(1, -2);
	}

	@Test
	void createOrderWaivesShippingAtSeventyFiveAndMergesDuplicateProducts() {
		when(productClient.getProduct(2)).thenReturn(product(2, "Mechanical Keyboard", "55.00", 30));
		when(productClient.getProduct(5)).thenReturn(product(5, "Laptop Stand", "30.00", 25));
		when(paymentClient.processPayment(any())).thenReturn(new PaymentResponse(1002, "paid"));

		CreateOrderRequest request = new CreateOrderRequest(
				9,
				List.of(
						new OrderItemRequest(2, 1),
						new OrderItemRequest(5, 1),
						new OrderItemRequest(2, 1)
				),
				"wallet"
		);

		OrderResponse response = orderService.createOrder(4, request);

		assertThat(response.getSubtotal()).isEqualByComparingTo("140.00");
		assertThat(response.getShippingFee()).isEqualByComparingTo("0.00");
		assertThat(response.getTotal()).isEqualByComparingTo("140.00");
		assertThat(response.getItems()).hasSize(2);
		verify(productClient).adjustStock(2, -2);
		verify(productClient).adjustStock(5, -1);
	}

	@Test
	void createOrderCancelsAndRestoresStockWhenPaymentFails() {
		when(productClient.getProduct(1)).thenReturn(product(1, "Wireless Mouse", "25.00", 50));
		when(paymentClient.processPayment(any())).thenReturn(new PaymentResponse(1003, "failed"));

		OrderResponse response = orderService.createOrder(7, request(3, 1, 1, "cash_on_delivery"));

		assertThat(response.getStatus()).isEqualTo("cancelled");
		verify(productClient).adjustStock(1, -1);
		verify(productClient).adjustStock(1, 1);
	}

	@Test
	void createOrderRestoresStockAndCancelsWhenPaymentServiceThrows() {
		when(productClient.getProduct(1)).thenReturn(product(1, "Wireless Mouse", "25.00", 50));
		when(paymentClient.processPayment(any())).thenThrow(new ExternalServiceException("down"));

		assertThatThrownBy(() -> orderService.createOrder(7, request(3, 1, 1, "card")))
				.isInstanceOf(ExternalServiceException.class);

		assertThat(savedOrders.get(42).getStatus()).isEqualTo("cancelled");
		verify(productClient).adjustStock(1, 1);
	}

	@Test
	void createOrderRejectsInsufficientStockBeforeSaving() {
		when(productClient.getProduct(1)).thenReturn(product(1, "Wireless Mouse", "25.00", 1));

		assertThatThrownBy(() -> orderService.createOrder(7, request(3, 1, 2, "card")))
				.isInstanceOf(ConflictException.class)
				.hasMessageContaining("Insufficient stock");

		verify(orderRepository, never()).saveAndFlush(any());
		verify(productClient, never()).adjustStock(anyInt(), anyInt());
	}

	@Test
	void getOrderByIdRejectsADifferentCustomer() {
		savedOrders.put(42, existingOrder("pending"));

		assertThatThrownBy(() -> orderService.getOrderById(42, 99, false))
				.isInstanceOf(ForbiddenException.class);
	}

	@Test
	void cancelOrderRestoresStockForTheOwner() {
		savedOrders.put(42, existingOrder("processing"));

		OrderResponse response = orderService.cancelOrder(42, 7, false);

		assertThat(response.getStatus()).isEqualTo("cancelled");
		assertThat(response.getUpdatedBy()).isNull();
		verify(productClient).adjustStock(1, 2);
	}

	@Test
	void cancelOrderReturnsConflictAfterShipment() {
		savedOrders.put(42, existingOrder("shipped"));

		assertThatThrownBy(() -> orderService.cancelOrder(42, 7, false))
				.isInstanceOf(ConflictException.class);

		verify(productClient, never()).adjustStock(anyInt(), anyInt());
	}

	@Test
	void updateStatusStoresTheAdminId() {
		savedOrders.put(42, existingOrder("processing"));

		OrderResponse response = orderService.updateOrderStatus(42, 15, "shipped");

		assertThat(response.getStatus()).isEqualTo("shipped");
		assertThat(response.getUpdatedBy()).isEqualTo(15);
	}

	@Test
	void createOrderKeepsOrderPendingWhenPaymentStaysPending() {
		when(productClient.getProduct(1)).thenReturn(product(1, "Wireless Mouse", "25.00", 50));
		when(paymentClient.processPayment(any())).thenReturn(new PaymentResponse(1004, "pending"));

		OrderResponse response = orderService.createOrder(7, request(3, 1, 1, "cash_on_delivery"));

		assertThat(response.getStatus()).isEqualTo("pending");
		verify(productClient).adjustStock(1, -1);
		verify(productClient, never()).adjustStock(1, 1);
	}

	@Test
	void cancelAfterRefundCancelsAProcessingOrderAndRestoresStock() {
		savedOrders.put(42, existingOrder("processing"));

		orderService.cancelAfterRefund(42, 99);

		assertThat(savedOrders.get(42).getStatus()).isEqualTo("cancelled");
		assertThat(savedOrders.get(42).getUpdatedBy()).isEqualTo(99);
		verify(productClient).adjustStock(1, 2);
	}

	@Test
	void cancelAfterRefundLeavesShippedOrdersUntouched() {
		savedOrders.put(42, existingOrder("shipped"));

		orderService.cancelAfterRefund(42, 99);

		assertThat(savedOrders.get(42).getStatus()).isEqualTo("shipped");
		verify(productClient, never()).adjustStock(anyInt(), anyInt());
	}

	private CreateOrderRequest request(int addressId, int productId, int quantity, String method) {
		return new CreateOrderRequest(
				addressId,
				List.of(new OrderItemRequest(productId, quantity)),
				method
		);
	}

	private ProductDto product(int id, String name, String price, int stock) {
		return new ProductDto(id, name, new BigDecimal(price), stock);
	}

	private Order existingOrder(String status) {
		Order order = new Order();
		order.setOrderId(42);
		order.setOrderReference("NOVA-TEST0001");
		order.setCustomerId(7);
		order.setAddressId(3);
		order.setSubtotal(new BigDecimal("50.00"));
		order.setShippingFee(new BigDecimal("5.00"));
		order.setTotal(new BigDecimal("55.00"));
		order.setStatus(status);
		order.setCreatedAt(LocalDateTime.of(2026, 12, 8, 12, 0));
		order.addItem(line(1, "Wireless Mouse", "25.00", 2));
		return order;
	}

	private com.nova.orders_service.entity.OrderItem line(int productId, String name, String price, int quantity) {
		com.nova.orders_service.entity.OrderItem item = new com.nova.orders_service.entity.OrderItem();
		item.setOrderItemId(1);
		item.setProductId(productId);
		item.setProductName(name);
		item.setUnitPrice(new BigDecimal(price));
		item.setQuantity(quantity);
		return item;
	}

	private void applyComputedColumns(Order order) {
		BigDecimal subtotal = order.getSubtotal() == null ? BigDecimal.ZERO : order.getSubtotal();
		BigDecimal shipping = subtotal.compareTo(new BigDecimal("75")) >= 0
				? new BigDecimal("0.00")
				: new BigDecimal("5.00");
		order.setShippingFee(shipping);
		order.setTotal(subtotal.add(shipping));
		order.setCreatedAt(LocalDateTime.of(2026, 12, 8, 18, 0));
		int nextId = 1;
		for (var item : order.getItems()) {
			item.setOrderItemId(nextId++);
		}
	}
}
