package com.devsu.demo.customer.infrastructure.persistence.jpa.mapper;

import com.devsu.demo.customer.domain.model.Customer;
import com.devsu.demo.customer.domain.model.Person;
import com.devsu.demo.customer.infrastructure.persistence.jpa.entity.CustomerEntity;
import com.devsu.demo.customer.infrastructure.persistence.jpa.entity.PersonEntity;

public final class CustomerMapper {

    private CustomerMapper() {
    }

    public static CustomerEntity toEntity(Customer customer) {
        return new CustomerEntity(
                customer.id(), toEntity(customer.person()), customer.passwordHash(), customer.status());
    }

    public static Customer toDomain(CustomerEntity entity) {
        return new Customer(
                entity.getId(), toDomain(entity.getPerson()), entity.getPasswordHash(), entity.getStatus());
    }

    private static PersonEntity toEntity(Person person) {
        return new PersonEntity(
                person.id(), person.idNumber(), person.name(), person.gender(),
                person.age(), person.address(), person.phone());
    }

    private static Person toDomain(PersonEntity entity) {
        return new Person(
                entity.getId(), entity.getIdNumber(), entity.getName(), entity.getGender(),
                entity.getAge(), entity.getAddress(), entity.getPhone());
    }
}
