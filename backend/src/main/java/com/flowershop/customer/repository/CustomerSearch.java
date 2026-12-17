package com.flowershop.customer.repository;

import com.flowershop.common.PageQuery;
import com.flowershop.customer.dto.CustomerRowResponse;
import com.flowershop.customer.service.PhoneNumber;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;

/** The customer list, with numbers calculated from the orders. */
@Repository
public class CustomerSearch {
    private static final int FREQUENT_ORDERS = 3;

    private final JdbcClient jdbc;

    public CustomerSearch(JdbcClient jdbc) { this.jdbc = jdbc; }

    public List<CustomerRowResponse> find(String search, PageQuery page) {
        return jdbc.sql("""
                select c.id, c.full_name, c.phone, c.latest_address, c.created_at,
                       count(o.id) as order_count,
                       coalesce(sum(coalesce(o.cash_received_cents, 0) - coalesce(o.refund_cents, 0)), 0)
                           as total_spent_cents,
                       count(o.id) filter (where o.status = 'completed') >= %d as frequent
                from customers c left join orders o on o.customer_id = c.id
                """.formatted(FREQUENT_ORDERS) + where(search) + """
                 group by c.id order by c.id desc limit :limit offset :offset
                """)
                .params(params(search)).param("limit", page.size()).param("offset", page.offset())
                .query((row, n) -> new CustomerRowResponse(row.getLong("id"), row.getString("full_name"),
                        row.getString("phone"), row.getString("latest_address"), row.getLong("order_count"),
                        row.getLong("total_spent_cents"), row.getBoolean("frequent"),
                        row.getTimestamp("created_at").toInstant()))
                .list();
    }

    public long count(String search) {
        return jdbc.sql("select count(*) from customers c " + where(search))
                .params(params(search)).query(Long.class).single();
    }

    /** Customers whose first order was after this time. */
    public long countSince(Instant start) {
        return jdbc.sql("select count(*) from customers where created_at >= :start")
                .param("start", start.atOffset(ZoneOffset.UTC)).query(Long.class).single();
    }

    public long countFrequent() {
        return jdbc.sql("""
                select count(*) from (select customer_id from orders where status = 'completed'
                                      group by customer_id having count(*) >= :orders) f
                """).param("orders", FREQUENT_ORDERS).query(Long.class).single();
    }

    private static String where(String search) {
        if (search == null) return "";
        String byName = "position(lower(:search) in lower(c.full_name)) > 0";
        return PhoneNumber.localDigits(search).isEmpty()
                ? " where " + byName
                : " where (" + byName + " or position(:digits in c.phone) > 0)";
    }

    private static Map<String, Object> params(String search) {
        if (search == null) return Map.of();
        String digits = PhoneNumber.localDigits(search);
        return digits.isEmpty() ? Map.of("search", search) : Map.of("search", search, "digits", digits);
    }
}
