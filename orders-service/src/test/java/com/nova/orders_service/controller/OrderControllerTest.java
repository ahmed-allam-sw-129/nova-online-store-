package com.nova.orders_service.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nova.orders_service.dto.CreateOrderRequest;
import com.nova.orders_service.dto.OrderItemResponse;
import com.nova.orders_service.dto.OrderResponse;
import com.nova.orders_service.exception.ConflictException;
import com.nova.orders_service.exception.GlobalExceptionHandler;
import com.nova.orders_service.service.OrderService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OrderController.class)
@Import(GlobalExceptionHandler.class)
class OrderControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private OrderService orderService;

	@Test
	void createOrderAcceptsTrailingSlashAndDefaultsPaymentMethod() throws Exception {
		when(orderService.createOrder(eq(7), any(CreateOrderRequest.class))).thenAnswer(invocation -> {
			CreateOrderRequest request = invocation.getArgument(1);
			return sample(request.getEffectivePaymentMethod());
		});

		mockMvc.perform(post("/api/orders/")
						.header("X-User-Id", 7)
						.header("X-User-Role", "customer")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"addressId":3,"items":[{"productId":1,"quantity":2}]}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("processing"))
				.andExpect(jsonPath("$.total").value(55.00))
				.andExpect(jsonPath("$.orderReference").value("NOVA-ABC12345"));

		ArgumentCaptor<CreateOrderRequest> captor = ArgumentCaptor.forClass(CreateOrderRequest.class);
		verify(orderService).createOrder(eq(7), captor.capture());
		assertThat(captor.getValue().getEffectivePaymentMethod()).isEqualTo("cash_on_delivery");
	}

	@Test
	void createOrderRejectsAdminAndMissingHeaders() throws Exception {
		mockMvc.perform(post("/api/orders")
						.header("X-User-Id", 7)
						.header("X-User-Role", "ADMIN")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"addressId":3,"items":[{"productId":1,"quantity":1}]}
								"""))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.status").value(403));

		mockMvc.perform(post("/api/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"addressId":3,"items":[{"productId":1,"quantity":1}]}
								"""))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("Missing required header: X-User-Id"));

		verify(orderService, never()).createOrder(anyInt(), any());
	}

	@Test
	void createOrderReturnsValidationErrors() throws Exception {
		mockMvc.perform(post("/api/orders")
						.header("X-User-Id", 7)
						.header("X-User-Role", "CUSTOMER")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"items":[{"productId":1,"quantity":0}],"paymentMethod":"bitcoin"}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.message").value("Validation failed"))
				.andExpect(jsonPath("$.errors.addressId").exists())
				.andExpect(jsonPath("$.errors['items[0].quantity']").exists())
				.andExpect(jsonPath("$.errors.paymentMethod").exists());
	}

	@Test
	void listOrdersIsAdminOnlyAndMyOrdersUsesTheCallerId() throws Exception {
		when(orderService.getAllOrders()).thenReturn(List.of(sample("card")));
		when(orderService.getOrdersByCustomer(7)).thenReturn(List.of(sample("card")));

		mockMvc.perform(get("/api/orders")
						.header("X-User-Id", 1)
						.header("X-User-Role", "ADMIN"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].orderId").value(42));

		mockMvc.perform(get("/api/orders/")
						.header("X-User-Id", 7)
						.header("X-User-Role", "CUSTOMER"))
				.andExpect(status().isForbidden());

		mockMvc.perform(get("/api/orders/my-orders/")
						.header("X-User-Id", 7)
						.header("X-User-Role", "CUSTOMER"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].customerId").value(7));

		verify(orderService).getOrdersByCustomer(7);
	}

	@Test
	void statusUpdateAndCancelFollowRoleRules() throws Exception {
		when(orderService.updateOrderStatus(42, 1, "shipped")).thenReturn(sample("card"));
		when(orderService.cancelOrder(42, 7, false)).thenReturn(sample("card"));
		when(orderService.cancelOrder(42, 1, true)).thenThrow(
				new ConflictException("Order cannot be cancelled because its status is 'shipped'")
		);

		mockMvc.perform(put("/api/orders/42/status/")
						.header("X-User-Id", 1)
						.header("X-User-Role", "ADMIN")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"status":"shipped"}
								"""))
				.andExpect(status().isOk());

		mockMvc.perform(put("/api/orders/42/status")
						.header("X-User-Id", 7)
						.header("X-User-Role", "CUSTOMER")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"status":"shipped"}
								"""))
				.andExpect(status().isForbidden());

		mockMvc.perform(put("/api/orders/42/status")
						.header("X-User-Id", 1)
						.header("X-User-Role", "ADMIN")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"status":"CONFIRMED"}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.status").exists());

		mockMvc.perform(put("/api/orders/42/cancel")
						.header("X-User-Id", 7)
						.header("X-User-Role", "CUSTOMER"))
				.andExpect(status().isOk());

		mockMvc.perform(put("/api/orders/42/cancel/")
						.header("X-User-Id", 1)
						.header("X-User-Role", "ADMIN"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409));
	}

	@Test
	void paymentStatusCallbackOnlyActsOnRefundsFromAnAdmin() throws Exception {
		mockMvc.perform(put("/api/orders/42/payment-status")
						.header("X-User-Id", 1)
						.header("X-User-Role", "ADMIN")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"paymentId":9,"paymentStatus":"REFUNDED"}
								"""))
				.andExpect(status().isNoContent());
		verify(orderService).cancelAfterRefund(42, 1);

		mockMvc.perform(put("/api/orders/42/payment-status")
						.header("X-User-Id", 7)
						.header("X-User-Role", "CUSTOMER")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"paymentId":9,"paymentStatus":"REFUNDED"}
								"""))
				.andExpect(status().isForbidden());

		mockMvc.perform(put("/api/orders/43/payment-status")
						.header("X-User-Id", 7)
						.header("X-User-Role", "CUSTOMER")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"paymentId":10,"paymentStatus":"PAID"}
								"""))
				.andExpect(status().isNoContent());
		verify(orderService, never()).cancelAfterRefund(eq(43), anyInt());

		mockMvc.perform(put("/api/orders/42/payment-status")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"paymentId":9}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.paymentStatus").exists());
	}

	private OrderResponse sample(String ignoredPaymentMethod) {
		return OrderResponse.builder()
				.orderId(42)
				.orderReference("NOVA-ABC12345")
				.customerId(7)
				.addressId(3)
				.subtotal(new BigDecimal("50.00"))
				.shippingFee(new BigDecimal("5.00"))
				.total(new BigDecimal("55.00"))
				.status("processing")
				.createdAt(LocalDateTime.of(2026, 12, 8, 18, 0))
				.items(List.of(OrderItemResponse.builder()
						.orderItemId(1)
						.productId(1)
						.productName("Wireless Mouse")
						.unitPrice(new BigDecimal("25.00"))
						.quantity(2)
						.build()))
				.build();
	}
}
