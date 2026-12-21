package com.flowershop.order.repository;

import com.flowershop.order.entity.Order;
import com.flowershop.order.entity.OrderStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import java.time.Instant;
import java.util.*;

public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

    /** Filled from the selected values, in the same order. */
    record StatusCount(OrderStatus status, long count) {}

    Optional<Order> findByCheckoutKey(UUID checkoutKey);

    Optional<Order> findByTrackingCode(String trackingCode);

    Optional<Order> findByOrderNumber(int orderNumber);

    List<Order> findTop5ByOrderByIdDesc();

    List<Order> findTop100ByCustomerIdOrderByIdDesc(long customerId);

    @Query(nativeQuery = true, value = "select nextval('order_number_seq')")
    int nextOrderNumber();

    /** Locks the order, so two status changes cannot run at the same time. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findForUpdate(long id);

    long countByStatus(OrderStatus status);

    long countByCreatedAtGreaterThanEqualAndStatusNot(Instant start, OrderStatus status);

    @Query("select coalesce(max(o.id), 0) from Order o")
    long newestId();

    @Query("""
           select o.status, count(o) from Order o group by o.status
           """)
    List<StatusCount> countEachStatus();

    @Query("select coalesce(sum(o.cashReceivedCents), 0) from Order o where o.cashReceivedAt >= :start")
    long cashReceivedSince(Instant start);

    @Query("select coalesce(sum(o.refundCents), 0) from Order o where o.refundedAt >= :start")
    long refundedSince(Instant start);
}
