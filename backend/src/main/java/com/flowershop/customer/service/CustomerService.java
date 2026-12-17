package com.flowershop.customer.service;

import com.flowershop.common.ApiException;
import com.flowershop.common.PageQuery;
import com.flowershop.common.PageResponse;
import com.flowershop.common.ShopTime;
import com.flowershop.common.Texts;
import com.flowershop.customer.dto.CustomerListResponse;
import com.flowershop.customer.dto.CustomerResponse;
import com.flowershop.customer.entity.Customer;
import com.flowershop.customer.repository.CustomerRepository;
import com.flowershop.customer.repository.CustomerSearch;
import com.flowershop.order.dto.OrderRowResponse;
import com.flowershop.order.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {
    private final CustomerRepository customers;
    private final CustomerSearch search;
    private final OrderRepository orders;
    private final ShopTime time;

    public CustomerService(CustomerRepository customers, CustomerSearch search,
                           OrderRepository orders, ShopTime time) {
        this.customers = customers;
        this.search = search;
        this.orders = orders;
        this.time = time;
    }

    @Transactional(readOnly = true)
    public CustomerListResponse find(String text, PageQuery page) {
        String words = Texts.clean(text);
        var rows = PageResponse.of(search.find(words, page), page, search.count(words));
        return new CustomerListResponse(rows, search.count(null),
                search.countSince(time.startOfMonth()), search.countFrequent());
    }

    @Transactional(readOnly = true)
    public CustomerResponse findOne(long id) {
        Customer c = customers.findById(id).orElseThrow(() -> ApiException.notFound("អតិថិជន"));
        var history = orders.findTop100ByCustomerIdOrderByIdDesc(id).stream().map(OrderRowResponse::of).toList();
        return new CustomerResponse(c.getId(), c.getFullName(), c.getPhone(), c.getLatestAddress(),
                c.getCreatedAt(), c.getUpdatedAt(), history);
    }
}
