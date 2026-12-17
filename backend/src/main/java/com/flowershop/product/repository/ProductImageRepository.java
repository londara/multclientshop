package com.flowershop.product.repository;

import com.flowershop.product.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {

    List<ProductImage> findByProductIdOrderBySortOrderAscIdAsc(long productId);

    Optional<ProductImage> findByIdAndProductId(long id, long productId);

    /** All photos of several products, the main photo of each product first. */
    List<ProductImage> findByProductIdInOrderBySortOrderAscIdAsc(Collection<Long> productIds);
}
