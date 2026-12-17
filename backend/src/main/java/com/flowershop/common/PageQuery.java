package com.flowershop.common;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

/** Reads ?page=0&size=20 from the URL. The size can never be more than 100. */
public record PageQuery(Integer page, Integer size) {

    public PageQuery {
        page = page == null ? 0 : Math.min(Math.max(page, 0), 1_000_000);
        size = size == null ? 20 : Math.min(Math.max(size, 1), 100);
    }

    public long offset() { return (long) page * size; }

    public PageRequest sortedBy(Sort sort) { return PageRequest.of(page, size, sort); }

    public PageRequest unsorted() { return PageRequest.of(page, size); }
}
