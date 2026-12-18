package com.flowershop.customer.repository;

import com.flowershop.customer.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import java.time.Instant;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /** A customer with this many completed orders is "frequent". */
    int FREQUENT_ORDERS = 3;

    Optional<Customer> findByPhone(String phone);

    /** Customers whose first order was after this time. */
    long countByCreatedAtGreaterThanEqual(Instant start);

    /** Creates the customer, or updates the name and address if the phone already exists. */
    @Modifying
    @Query(nativeQuery = true, value = """
           insert into customers (full_name, phone, latest_address) values (:name, :phone, :address)
           on conflict (phone) do update
             set full_name = excluded.full_name, latest_address = excluded.latest_address, updated_at = now()
           """)
    void saveByPhone(String name, String phone, String address);

    /** One row of the customer list. Spring fills it from the column names. */
    interface CustomerRow {
        long getId();
        String getFullName();
        String getPhone();
        String getLatestAddress();
        long getOrderCount();
        long getTotalSpentCents();
        boolean getFrequent();
        Instant getCreatedAt();
    }

    /** An empty search means all customers. Digits are also searched in the phone number. */
    String SEARCH = """
            where position(lower(:search) in lower(c.full_name)) > 0
               or (:digits <> '' and position(:digits in c.phone) > 0)
            """;

    /** The customer list, with numbers calculated from the orders. */
    @Query(nativeQuery = true, countQuery = "select count(*) from customers c " + SEARCH, value = """
            select c.id as "id", c.full_name as "fullName", c.phone as "phone",
                   c.latest_address as "latestAddress", c.created_at as "createdAt",
                   count(o.id) as "orderCount",
                   coalesce(sum(coalesce(o.cash_received_cents, 0) - coalesce(o.refund_cents, 0)), 0)
                       as "totalSpentCents",
                   count(o.id) filter (where o.status = 'completed') >= """ + FREQUENT_ORDERS + """
                        as "frequent"
            from customers c left join orders o on o.customer_id = c.id
            """ + SEARCH + " group by c.id order by c.id desc")
    Page<CustomerRow> findRows(String search, String digits, Pageable page);

    @Query(nativeQuery = true, value = """
            select count(*) from (select customer_id from orders where status = 'completed'
                                  group by customer_id having count(*) >= """ + FREQUENT_ORDERS + ") f")
    long countFrequent();
}
