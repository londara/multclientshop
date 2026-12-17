package com.flowershop.order.dto;

import com.flowershop.common.ShopTime;
import com.flowershop.common.Texts;
import com.flowershop.customer.service.PhoneNumber;
import com.flowershop.order.entity.Order;
import com.flowershop.order.entity.OrderStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import java.time.LocalDate;
import java.util.ArrayList;

/** The filters of the admin order list. Empty filters are ignored. */
public record OrderFilters(OrderStatus status, String search, LocalDate from, LocalDate to) {

    public Specification<Order> toSpecification(ShopTime time) {
        return (order, query, cb) -> {
            var all = new ArrayList<Predicate>();
            if (status != null) all.add(cb.equal(order.get("status"), status));
            if (from != null) all.add(cb.greaterThanOrEqualTo(order.get("createdAt"), time.startOf(from)));
            if (to != null) all.add(cb.lessThan(order.get("createdAt"), time.startOf(to.plusDays(1))));

            String words = Texts.clean(search);
            if (words != null) {
                var any = new ArrayList<Predicate>();
                any.add(cb.gt(cb.locate(cb.lower(order.get("contactName")), words.toLowerCase()), 0));
                String phone = PhoneNumber.localDigits(words);
                if (!phone.isEmpty()) any.add(cb.gt(cb.locate(order.get("contactPhone"), phone), 0));
                String number = words.replaceAll("(?i)^#?(ORD-)?", "");      // "#ORD-1042" or "1042"
                if (number.matches("[0-9]{1,9}")) any.add(cb.equal(order.get("orderNumber"), Integer.valueOf(number)));
                all.add(cb.or(any.toArray(Predicate[]::new)));
            }
            return cb.and(all.toArray(Predicate[]::new));
        };
    }
}
