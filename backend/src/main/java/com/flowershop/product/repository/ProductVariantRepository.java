package com.flowershop.product.repository;

import com.flowershop.product.entity.ProductVariant;
import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {

    /** Loads the sizes with their product and category in one query. */
    @Query("""
           select v from ProductVariant v join fetch v.product p join fetch p.category
           where v.id in :ids
           """)
    List<ProductVariant> findWithProduct(Collection<Long> ids);

    /**
     * Adds or takes stock in one database step, so two customers can never buy the same last plant.
     * Returns 1 if it worked, or 0 if the stock would go below zero.
     */
    @Modifying
    @Query("""
           update ProductVariant v set v.stockQty = v.stockQty + :change
           where v.id = :id and v.stockQty + :change >= 0
           """)
    int changeStock(long id, int change);

    @Query("select v.stockQty from ProductVariant v where v.id = :id")
    int stockOf(long id);

    @Query("""
           select count(v) from ProductVariant v
           where v.active = true and v.product.deletedAt is null and v.stockQty <= v.lowStockLevel
           """)
    long countLowStock();
}
