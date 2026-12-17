package com.devsu.demo.customer.application.query;

import com.devsu.demo.customer.domain.model.Customer;
import java.util.List;

/** One page of customers. {@code totalItems} counts the customers in every page. */
public record CustomerPage(int page, int size, long totalItems, List<Customer> items) {
}
