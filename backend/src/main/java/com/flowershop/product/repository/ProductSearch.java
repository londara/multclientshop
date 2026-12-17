package com.flowershop.product.repository;

import com.flowershop.common.PageQuery;
import com.flowershop.product.dto.ProductSort;
import com.flowershop.product.dto.StockFilter;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import java.util.*;

/** Product lists. Plain SQL is clearer here, because each row combines several tables. */
@Repository
public class ProductSearch {

    public record ProductRow(long id, String name, String unitLabel, String categoryName, boolean visible,
                             int minPrice, int maxPrice, long stock, boolean lowStock, String imagePath) {}

    public record Result(List<ProductRow> rows, long total) {}

    private static final String SELECT = """
            select p.id, p.name, p.unit_label, c.name as category_name, p.is_visible as visible,
                   coalesce(v.min_price, 0) as min_price, coalesce(v.max_price, 0) as max_price,
                   coalesce(v.stock, 0) as stock, coalesce(v.low_stock, false) as low_stock,
                   (select i.image_path from product_images i where i.product_id = p.id
                    order by i.sort_order, i.id limit 1) as image_path
            """;

    private static final String FROM = """
            from products p
            join categories c on c.id = p.category_id
            left join (select product_id, min(price_cents) as min_price, max(price_cents) as max_price,
                              sum(stock_qty) as stock, bool_or(stock_qty <= low_stock_level) as low_stock,
                              bool_or(stock_qty = 0) as has_sold_out
                       from product_variants where is_active group by product_id) v on v.product_id = p.id
            where p.deleted_at is null
            """;

    private final JdbcClient jdbc;

    public ProductSearch(JdbcClient jdbc) { this.jdbc = jdbc; }

    /** Only products that customers can buy. */
    public Result forShop(String search, Long categoryId, ProductSort sort, PageQuery page) {
        var where = new StringBuilder(FROM).append(" and p.is_visible and c.is_active and v.product_id is not null");
        var params = filters(where, search, categoryId);
        return run(where, params, " order by " + sort.sql(), page);
    }

    /** Also hidden products. */
    public Result forAdmin(String search, Long categoryId, StockFilter stock, PageQuery page) {
        var where = new StringBuilder(FROM);
        var params = filters(where, search, categoryId);
        if (stock == StockFilter.low) where.append(" and v.low_stock");
        if (stock == StockFilter.out) where.append(" and v.has_sold_out");
        return run(where, params, " order by p.id desc", page);
    }

    /** Values are always sent as parameters, never joined into the SQL text. */
    private static Map<String, Object> filters(StringBuilder where, String search, Long categoryId) {
        var params = new HashMap<String, Object>();
        if (search != null) {
            where.append(" and position(lower(:search) in lower(p.name)) > 0");
            params.put("search", search);
        }
        if (categoryId != null) {
            where.append(" and p.category_id = :categoryId");
            params.put("categoryId", categoryId);
        }
        return params;
    }

    private Result run(StringBuilder where, Map<String, Object> params, String orderBy, PageQuery page) {
        long total = jdbc.sql("select count(*) " + where).params(params).query(Long.class).single();
        var rows = jdbc.sql(SELECT + where + orderBy + " limit :limit offset :offset")
                .params(params).param("limit", page.size()).param("offset", page.offset())
                .query(ProductRow.class).list();
        return new Result(rows, total);
    }
}
