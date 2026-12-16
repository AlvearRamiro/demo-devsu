package com.devsu.demo.customer.domain.model;

import com.devsu.demo.customer.domain.enums.Gender;
import com.devsu.demo.customer.domain.exception.InvalidCustomerException;
import java.util.UUID;
import java.util.regex.Pattern;

public record Person(
        UUID id,
        String idNumber,
        String name,
        Gender gender,
        int age,
        String address,
        String phone) {

    private static final int MAX_AGE = 150;
    private static final Pattern ID_NUMBER = Pattern.compile("[0-9]{5,20}");
    private static final Pattern INTERNATIONAL_PHONE = Pattern.compile("\\+[1-9][0-9]{7,14}");

    public Person {
        if (idNumber == null || !ID_NUMBER.matcher(idNumber).matches()) {
            throw new InvalidCustomerException("ID number must have between 5 and 20 digits");
        }
        if (name == null || name.isBlank()) {
            throw new InvalidCustomerException("Name is required");
        }
        if (age < 0 || age > MAX_AGE) {
            throw new InvalidCustomerException("Age must be between 0 and " + MAX_AGE);
        }
        if (phone == null || !INTERNATIONAL_PHONE.matcher(phone).matches()) {
            throw new InvalidCustomerException("Phone must look like +573119876543");
        }
    }
}
