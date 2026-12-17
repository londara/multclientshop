package com.flowershop.category.repository;

import com.flowershop.category.entity.Category;
import org.springframework.data.jpa.repository.*;
import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    /** Filled from the selected values, in the same order. */
    record CategoryCount(Category category, long productCount) {}

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, long id);

    /** Active categories, with the number of products for sale. */
    @Query("""
           select c,
               (select count(p) from Product p
                where p.category = c and p.visible = true and p.deletedAt is null
                  and exists (select v.id from ProductVariant v where v.product = p and v.active = true))
           from Category c where c.active = true order by c.sortOrder, c.id
           """)
    List<CategoryCount> findForShop();

    /** All categories, with the number of products that are not deleted. */
    @Query("""
           select c,
               (select count(p) from Product p where p.category = c and p.deletedAt is null)
           from Category c order by c.sortOrder, c.id
           """)
    List<CategoryCount> findForAdmin();
}
