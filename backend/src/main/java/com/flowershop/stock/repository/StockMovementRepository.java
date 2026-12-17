package com.flowershop.stock.repository;

import com.flowershop.stock.dto.StockMovementResponse;
import com.flowershop.stock.entity.StockMovement;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    /** The selected values fill StockMovementResponse, in the same order. */
    @Query(value = """
           select m.id, m.changeQty, m.reason, m.note, o.orderNumber, m.createdAt, u.fullName
           from StockMovement m left join Order o on o.id = m.orderId left join m.createdBy u
           where m.variantId = :variantId order by m.id desc
           """,
           countQuery = "select count(m) from StockMovement m where m.variantId = :variantId")
    Page<StockMovementResponse> findByVariant(long variantId, Pageable page);

    /** Below zero: the order still holds this stock. Zero: the stock was returned. */
    @Query("""
           select coalesce(sum(m.changeQty), 0) from StockMovement m
           where m.orderId = :orderId and m.variantId = :variantId
           """)
    long totalForOrder(long orderId, long variantId);
}
