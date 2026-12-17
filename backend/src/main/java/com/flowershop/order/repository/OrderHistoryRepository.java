package com.flowershop.order.repository;

import com.flowershop.order.entity.OrderHistory;
import com.flowershop.order.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface OrderHistoryRepository extends JpaRepository<OrderHistory, Long> {

    List<OrderHistory> findByOrderIdOrderById(long orderId);

    /** The newest change to this status. */
    Optional<OrderHistory> findFirstByOrderIdAndToStatusOrderByIdDesc(long orderId, OrderStatus status);
}
