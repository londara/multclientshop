package com.flowershop.product.repository;

import com.flowershop.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByIdAndDeletedAtIsNull(long id);

    boolean existsByCategoryId(long categoryId);

    long countByCategoryIdAndDeletedAtIsNull(long categoryId);
}
