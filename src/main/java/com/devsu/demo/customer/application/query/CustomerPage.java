package com.devsu.demo.customer.application.query;

import com.devsu.demo.customer.domain.model.Customer;
import java.util.List;

public record CustomerPage(int page, int size, long totalItems, List<Customer> items) {
}
