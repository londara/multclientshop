package com.flowershop.customer.repository;

import com.flowershop.customer.entity.Customer;
import org.springframework.data.jpa.repository.*;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByPhone(String phone);

    /** Creates the customer, or updates the name and address if the phone already exists. */
    @Modifying
    @Query(nativeQuery = true, value = """
           insert into customers (full_name, phone, latest_address) values (:name, :phone, :address)
           on conflict (phone) do update
             set full_name = excluded.full_name, latest_address = excluded.latest_address, updated_at = now()
           """)
    void saveByPhone(String name, String phone, String address);
}
