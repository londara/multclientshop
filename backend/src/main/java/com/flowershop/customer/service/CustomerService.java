package com.flowershop.customer.service;

import com.flowershop.common.ApiException;
import com.flowershop.common.PageQuery;
import com.flowershop.common.PageResponse;
import com.flowershop.common.ShopTime;
import com.flowershop.common.Texts;
import com.flowershop.customer.dto.CustomerListResponse;
import com.flowershop.customer.dto.CustomerResponse;
import com.flowershop.customer.dto.CustomerRowResponse;
import com.flowershop.customer.entity.Customer;
import com.flowershop.customer.repository.CustomerRepository;
import com.flowershop.order.dto.OrderRowResponse;
import com.flowershop.order.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {
    private final CustomerRepository customers;
    private final OrderRepository orders;
    private final ShopTime time;

    public CustomerService(CustomerRepository customers, OrderRepository orders, ShopTime time) {
        this.customers = customers;
        this.orders = orders;
        this.time = time;
    }

    @Transactional(readOnly = true)
    public CustomerListResponse find(String text, PageQuery page) {
        String words = Texts.clean(text);
        String search = words == null ? "" : words;
        var rows = customers.findRows(search, PhoneNumber.localDigits(search), page.unsorted())
                .map(r -> new CustomerRowResponse(r.getId(), r.getFullName(), r.getPhone(), r.getLatestAddress(),
                        r.getOrderCount(), r.getTotalSpentCents(), r.getFrequent(), r.getCreatedAt()));
        return new CustomerListResponse(PageResponse.of(rows), customers.count(),
                customers.countByCreatedAtGreaterThanEqual(time.startOfMonth()), customers.countFrequent());
    }

    @Transactional(readOnly = true)
    public CustomerResponse findOne(long id) {
        Customer c = customers.findById(id).orElseThrow(() -> ApiException.notFound("អតិថិជន"));
        var history = orders.findTop100ByCustomerIdOrderByIdDesc(id).stream().map(OrderRowResponse::of).toList();
        return new CustomerResponse(c.getId(), c.getFullName(), c.getPhone(), c.getLatestAddress(),
                c.getCreatedAt(), c.getUpdatedAt(), history);
    }
}
