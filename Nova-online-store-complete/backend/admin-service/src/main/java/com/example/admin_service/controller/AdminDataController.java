package com.example.admin_service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Timestamp;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Read-only data for the admin dashboard pages: Orders, Payments, Customers.
 * All routes live under /api/admin/** so they require the ADMIN role (JWT).
 */
@Slf4j
@Tag(name = "Admin Data", description = "Read-only data for the dashboard: orders, payments, customers")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminDataController {

    private final JdbcTemplate jdbc;

    /** Customers table of the storefront database (same SQL Server instance). */
    @Value("${app.customers-table:Nova_store.dbo.CUSTOMERS}")
    private String customersTable;

    @Operation(summary = "List orders")
    @GetMapping("/orders")
    public List<Map<String, Object>> orders() {
        return jdbc.query(
                "SELECT id, order_reference, customer_id, product_name, quantity, total, status, payment_status "
                        + "FROM orders ORDER BY id",
                (rs, i) -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", rs.getInt("id"));
                    m.put("orderReference", rs.getString("order_reference"));
                    m.put("customerId", rs.getObject("customer_id"));
                    m.put("productName", rs.getString("product_name"));
                    m.put("quantity", rs.getInt("quantity"));
                    m.put("total", rs.getBigDecimal("total"));
                    m.put("status", rs.getString("status"));
                    m.put("paymentStatus", rs.getString("payment_status"));
                    return m;
                });
    }

    @Operation(summary = "List payments")
    @GetMapping("/payments")
    public List<Map<String, Object>> payments() {
        return jdbc.query(
                "SELECT id, order_id, amount, method, status FROM payments ORDER BY id",
                (rs, i) -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("id", rs.getInt("id"));
                    m.put("orderId", rs.getInt("order_id"));
                    m.put("amount", rs.getBigDecimal("amount"));
                    m.put("method", rs.getString("method"));
                    m.put("status", rs.getString("status"));
                    return m;
                });
    }

    @Operation(summary = "List customers")
    @GetMapping("/customers")
    public List<Map<String, Object>> customers() {
        try {
            return jdbc.query(
                    "SELECT CustomerId, CustomerName, CustomerEmail, CustomerPhone FROM " + customersTable
                            + " ORDER BY CustomerId",
                    (rs, i) -> {
                        Map<String, Object> m = new LinkedHashMap<>();
                        m.put("id", rs.getInt("CustomerId"));
                        m.put("name", rs.getString("CustomerName"));
                        m.put("email", rs.getString("CustomerEmail"));
                        m.put("phone", rs.getString("CustomerPhone"));
                        return m;
                    });
        } catch (Exception e) {
            log.warn("Could not read customers from {}: {}", customersTable, e.getMessage());
            return List.of();
        }
    }

    /** Dates the pages show (Orders / Payments / Customers), keyed by row id. */
    @Operation(summary = "Created-at dates for orders, payments and customers")
    @GetMapping("/extras")
    public Map<String, Map<Integer, String>> extras() {
        Map<String, Map<Integer, String>> out = new LinkedHashMap<>();
        out.put("orders", dates("SELECT id, created_at FROM orders"));
        out.put("payments", dates("SELECT id, created_at FROM payments"));
        try {
            out.put("customers", dates("SELECT CustomerId, Created_at FROM " + customersTable));
        } catch (Exception e) {
            log.warn("Could not read customer dates from {}: {}", customersTable, e.getMessage());
            out.put("customers", Map.of());
        }
        return out;
    }

    private Map<Integer, String> dates(String sql) {
        Map<Integer, String> m = new LinkedHashMap<>();
        jdbc.query(sql, rs -> {
            Timestamp t = rs.getTimestamp(2);
            m.put(rs.getInt(1), t == null ? null : t.toInstant().toString());
        });
        return m;
    }
}