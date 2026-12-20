package com.devsu.demo.customer.application.mapper;

import com.devsu.demo.customer.application.cqrs.command.PersonCommandData;
import com.devsu.demo.customer.domain.model.Person;
import java.util.UUID;

public final class PersonCommandMapper {

    private PersonCommandMapper() {
    }

    public static Person toPerson(UUID personId, PersonCommandData data) {
        return new Person(
                personId, data.idNumber(), data.name(), data.gender(),
                data.age(), data.address(), data.phone());
    }
}
