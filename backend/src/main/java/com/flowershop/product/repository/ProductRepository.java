package com.flowershop.product.repository;

import com.flowershop.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByIdAndDeletedAtIsNull(long id);

    boolean existsByCategoryId(long categoryId);

    long countByCategoryIdAndDeletedAtIsNull(long categoryId);

    /** One row of a product list. Spring fills it from the column names. */
    interface ProductRow {
        long getId();
        String getName();
        String getShopName();
        String getUnitLabel();
        String getCategoryName();
        boolean getVisible();
        int getMinPrice();
        int getMaxPrice();
        long getStock();
        boolean getLowStock();
        String getImagePath();
    }

    // The lists use SQL, because each row combines several tables.
    // Values are always parameters. An empty search and category 0 mean "all".

    String SELECT = """
            select p.id as "id", p.name as "name", p.shop_name as "shopName", p.unit_label as "unitLabel", c.name as "categoryName",
                   p.is_visible as "visible",
                   coalesce(v.min_price, 0) as "minPrice", coalesce(v.max_price, 0) as "maxPrice",
                   coalesce(v.stock, 0) as "stock", coalesce(v.low_stock, false) as "lowStock",
                   (select i.image_path from product_images i where i.product_id = p.id
                    order by i.sort_order, i.id limit 1) as "imagePath"
            """;

    String FROM = """
            from products p
            join categories c on c.id = p.category_id
            left join (select product_id, min(price_cents) as min_price, max(price_cents) as max_price,
                              sum(stock_qty) as stock, bool_or(stock_qty <= low_stock_level) as low_stock,
                              bool_or(stock_qty = 0) as has_sold_out
                       from product_variants where is_active group by product_id) v on v.product_id = p.id
            where p.deleted_at is null
              and position(lower(:search) in lower(p.name)) > 0
              and (:categoryId = 0 or p.category_id = :categoryId)
            """;

    /** Only products that customers can buy. */
    String FOR_SHOP = FROM + " and p.is_visible and c.is_active and v.product_id is not null ";

    /** Also hidden products. Stock is "", "low" or "out". An empty shop means all shops. */
    String FOR_ADMIN = FROM + """
             and (:stock = '' or (:stock = 'low' and v.low_stock) or (:stock = 'out' and v.has_sold_out))
             and (:shop = '' or p.shop_name = :shop)
            """;

    /** Sort is a name of ProductSort: NEWEST, PRICE or BEST_SELLING. */
    @Query(nativeQuery = true, countQuery = "select count(*) " + FOR_SHOP, value = SELECT + FOR_SHOP + """
            order by
              case when :sort = 'PRICE' then v.min_price end,
              case when :sort = 'BEST_SELLING' then
                (select coalesce(sum(oi.quantity), 0) from order_items oi
                 join orders o on o.id = oi.order_id and o.status = 'completed'
                 join product_variants pv on pv.id = oi.variant_id
                 where pv.product_id = p.id) end desc,
              p.id desc
            """)
    Page<ProductRow> findForShop(String search, long categoryId, String sort, Pageable page);

    @Query(nativeQuery = true, countQuery = "select count(*) " + FOR_ADMIN,
           value = SELECT + FOR_ADMIN + " order by p.id desc")
    Page<ProductRow> findForAdmin(String search, long categoryId, String stock, String shop, Pageable page);

    /** Each shop name once, A to Z, for the shop filter. */
    @Query("select distinct p.shopName from Product p where p.deletedAt is null and p.shopName is not null order by p.shopName")
    List<String> findShopNames();
}
