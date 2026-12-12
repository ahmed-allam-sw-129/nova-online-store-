package com.nova.orders_service.controller;

import com.nova.orders_service.dto.CreateOrderRequest;
import com.nova.orders_service.dto.OrderResponse;
import com.nova.orders_service.dto.PaymentStatusUpdateRequest;
import com.nova.orders_service.dto.UpdateOrderStatusRequest;
import com.nova.orders_service.exception.ForbiddenException;
import com.nova.orders_service.exception.UnauthorizedException;
import com.nova.orders_service.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Create, query, update, and cancel orders")
public class OrderController {

	public static final String USER_ID_HEADER = "X-User-Id";
	public static final String USER_ROLE_HEADER = "X-User-Role";

	private final OrderService orderService;

	@PostMapping({"", "/"})
	@Operation(summary = "Create a new order")
	@GatewayHeaders
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Order created"),
			@ApiResponse(responseCode = "200", description = "Order returned"),
			@ApiResponse(responseCode = "400", description = "Validation failed"),
			@ApiResponse(responseCode = "401", description = "Missing user headers"),
			@ApiResponse(responseCode = "403", description = "Customer role is required"),
			@ApiResponse(responseCode = "404", description = "Product not found"),
			@ApiResponse(responseCode = "409", description = "Insufficient stock or order conflict"),
			@ApiResponse(responseCode = "502", description = "Product or payment service unavailable")
	})
	public ResponseEntity<OrderResponse> createOrder(
			@RequestHeader(USER_ID_HEADER) Integer userId,
			@RequestHeader(USER_ROLE_HEADER) String role,
			@Valid @RequestBody CreateOrderRequest request
	) {
		requireUser(userId);
		requireRole(role, "CUSTOMER");
		OrderResponse created = orderService.createOrder(userId, request);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}

	@GetMapping({"", "/"})
	@Operation(summary = "List all orders")
	@GatewayHeaders
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "All orders"),
			@ApiResponse(responseCode = "201", description = "Not used"),
			@ApiResponse(responseCode = "400", description = "Invalid request"),
			@ApiResponse(responseCode = "401", description = "Missing user headers"),
			@ApiResponse(responseCode = "403", description = "Admin role is required"),
			@ApiResponse(responseCode = "404", description = "Not found"),
			@ApiResponse(responseCode = "409", description = "Conflict"),
			@ApiResponse(responseCode = "502", description = "Upstream service failure")
	})
	public List<OrderResponse> getAllOrders(
			@RequestHeader(USER_ID_HEADER) Integer userId,
			@RequestHeader(USER_ROLE_HEADER) String role
	) {
		requireUser(userId);
		requireRole(role, "ADMIN");
		return orderService.getAllOrders();
	}

	@GetMapping({"/my-orders", "/my-orders/"})
	@Operation(summary = "List orders for the current customer")
	@GatewayHeaders
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Customer orders"),
			@ApiResponse(responseCode = "201", description = "Not used"),
			@ApiResponse(responseCode = "400", description = "Invalid request"),
			@ApiResponse(responseCode = "401", description = "Missing user headers"),
			@ApiResponse(responseCode = "403", description = "Customer role is required"),
			@ApiResponse(responseCode = "404", description = "Not found"),
			@ApiResponse(responseCode = "409", description = "Conflict"),
			@ApiResponse(responseCode = "502", description = "Upstream service failure")
	})
	public List<OrderResponse> getMyOrders(
			@RequestHeader(USER_ID_HEADER) Integer userId,
			@RequestHeader(USER_ROLE_HEADER) String role
	) {
		requireUser(userId);
		requireRole(role, "CUSTOMER");
		return orderService.getOrdersByCustomer(userId);
	}

	@GetMapping({"/{id}", "/{id}/"})
	@Operation(summary = "Get one order")
	@GatewayHeaders
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Order details"),
			@ApiResponse(responseCode = "201", description = "Not used"),
			@ApiResponse(responseCode = "400", description = "Invalid order id"),
			@ApiResponse(responseCode = "401", description = "Missing user headers"),
			@ApiResponse(responseCode = "403", description = "Caller is not the owner or an admin"),
			@ApiResponse(responseCode = "404", description = "Order not found"),
			@ApiResponse(responseCode = "409", description = "Conflict"),
			@ApiResponse(responseCode = "502", description = "Upstream service failure")
	})
	public OrderResponse getOrder(
			@PathVariable Integer id,
			@RequestHeader(USER_ID_HEADER) Integer userId,
			@RequestHeader(USER_ROLE_HEADER) String role
	) {
		requireUser(userId);
		return orderService.getOrderById(id, userId, isAdmin(role));
	}

	@PutMapping({"/{id}/status", "/{id}/status/"})
	@Operation(summary = "Update order status")
	@GatewayHeaders
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Status updated"),
			@ApiResponse(responseCode = "201", description = "Not used"),
			@ApiResponse(responseCode = "400", description = "Invalid status"),
			@ApiResponse(responseCode = "401", description = "Missing user headers"),
			@ApiResponse(responseCode = "403", description = "Admin role is required"),
			@ApiResponse(responseCode = "404", description = "Order not found"),
			@ApiResponse(responseCode = "409", description = "Status change is not allowed"),
			@ApiResponse(responseCode = "502", description = "Upstream service failure")
	})
	public OrderResponse updateStatus(
			@PathVariable Integer id,
			@RequestHeader(USER_ID_HEADER) Integer userId,
			@RequestHeader(USER_ROLE_HEADER) String role,
			@Valid @RequestBody UpdateOrderStatusRequest request
	) {
		requireUser(userId);
		requireRole(role, "ADMIN");
		return orderService.updateOrderStatus(id, userId, request.getStatus());
	}

	@PutMapping({"/{id}/cancel", "/{id}/cancel/"})
	@Operation(summary = "Cancel an order")
	@GatewayHeaders
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Order cancelled"),
			@ApiResponse(responseCode = "201", description = "Not used"),
			@ApiResponse(responseCode = "400", description = "Invalid order id"),
			@ApiResponse(responseCode = "401", description = "Missing user headers"),
			@ApiResponse(responseCode = "403", description = "Caller is not the owner or an admin"),
			@ApiResponse(responseCode = "404", description = "Order not found"),
			@ApiResponse(responseCode = "409", description = "Order can no longer be cancelled"),
			@ApiResponse(responseCode = "502", description = "Upstream service failure")
	})
	public OrderResponse cancelOrder(
			@PathVariable Integer id,
			@RequestHeader(USER_ID_HEADER) Integer userId,
			@RequestHeader(USER_ROLE_HEADER) String role
	) {
		requireUser(userId);
		return orderService.cancelOrder(id, userId, isAdmin(role));
	}

	@PutMapping({"/{id}/payment-status", "/{id}/payment-status/"})
	@Operation(summary = "Receive a payment status change from the payment-service")
	@ApiResponses({
			@ApiResponse(responseCode = "204", description = "Acknowledged"),
			@ApiResponse(responseCode = "400", description = "Validation failed"),
			@ApiResponse(responseCode = "401", description = "Missing user headers (refund only)"),
			@ApiResponse(responseCode = "403", description = "Admin role is required (refund only)"),
			@ApiResponse(responseCode = "404", description = "Order not found")
	})
	public ResponseEntity<Void> updatePaymentStatus(
			@PathVariable Integer id,
			@RequestHeader(value = USER_ID_HEADER, required = false) Integer userId,
			@RequestHeader(value = USER_ROLE_HEADER, required = false) String role,
			@Valid @RequestBody PaymentStatusUpdateRequest request
	) {
		if ("REFUNDED".equalsIgnoreCase(request.getPaymentStatus())) {
			requireUser(userId);
			requireRole(role, "ADMIN");
			orderService.cancelAfterRefund(id, userId);
		}
		return ResponseEntity.noContent().build();
	}

	private void requireUser(Integer userId) {
		if (userId == null) {
			throw new UnauthorizedException("X-User-Id header is required");
		}
	}

	private void requireRole(String role, String expected) {
		String normalized = normalizeRole(role);
		if (!expected.equals(normalized)) {
			throw new ForbiddenException("This action requires the " + expected + " role");
		}
	}

	private boolean isAdmin(String role) {
		return "ADMIN".equals(normalizeRole(role));
	}

	private String normalizeRole(String role) {
		if (role == null || role.isBlank()) {
			throw new UnauthorizedException("X-User-Role header is required");
		}
		String normalized = role.trim().toUpperCase();
		if (!"CUSTOMER".equals(normalized) && !"ADMIN".equals(normalized)) {
			throw new ForbiddenException("X-User-Role must be CUSTOMER or ADMIN");
		}
		return normalized;
	}
}
