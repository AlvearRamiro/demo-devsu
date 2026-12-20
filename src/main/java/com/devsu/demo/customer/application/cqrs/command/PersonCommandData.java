package com.devsu.demo.customer.application.cqrs.command;

import com.devsu.demo.customer.domain.enums.Gender;

public record PersonCommandData(
        String idNumber,
        String name,
        Gender gender,
        int age,
        String address,
        String phone) {
}
