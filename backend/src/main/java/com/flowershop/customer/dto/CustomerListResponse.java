package com.flowershop.customer.dto;

import com.flowershop.common.PageResponse;

public record CustomerListResponse(PageResponse<CustomerRowResponse> customers, long totalCustomers,
                                   long newThisMonth, long frequentCustomers) {}
