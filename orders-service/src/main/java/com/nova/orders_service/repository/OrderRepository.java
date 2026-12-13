package com.nova.orders_service.repository;

import com.nova.orders_service.entity.Order;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {

	@EntityGraph(attributePaths = "items")
	List<Order> findAllByOrderByCreatedAtDesc();

	@EntityGraph(attributePaths = "items")
	List<Order> findByCustomerIdOrderByCreatedAtDesc(Integer customerId);

	@EntityGraph(attributePaths = "items")
	Optional<Order> findWithItemsByOrderId(Integer orderId);

	Optional<Order> findByOrderReference(String orderReference);
}
