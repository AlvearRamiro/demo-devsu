package com.devsu.demo.customer.presentation.rest.mapper;

import com.devsu.demo.customer.application.command.CreateCustomerCommand;
import com.devsu.demo.customer.application.command.PersonCommandData;
import com.devsu.demo.customer.application.command.UpdateCustomerCommand;
import com.devsu.demo.customer.application.query.CustomerPage;
import com.devsu.demo.customer.domain.enums.CustomerStatus;
import com.devsu.demo.customer.domain.enums.Gender;
import com.devsu.demo.customer.domain.model.Customer;
import com.devsu.demo.customer.domain.model.Person;
import com.devsu.demo.customer.domain.valueobject.RawPassword;
import com.devsu.demo.customer.presentation.rest.generated.model.CreateCustomerRequest;
import com.devsu.demo.customer.presentation.rest.generated.model.CustomerDetails;
import com.devsu.demo.customer.presentation.rest.generated.model.CustomerPageResponse;
import com.devsu.demo.customer.presentation.rest.generated.model.CustomerResponse;
import com.devsu.demo.customer.presentation.rest.generated.model.UpdateCustomerRequest;
import java.util.Optional;
import java.util.UUID;

/** Converts between the classes generated from the OpenAPI contract and the application. */
public final class CustomerRestMapper {

    private CustomerRestMapper() {
    }

    public static CreateCustomerCommand toCommand(CreateCustomerRequest request) {
        return new CreateCustomerCommand(
                toCommandData(request),
                new RawPassword(request.getPassword()));
    }

    public static UpdateCustomerCommand toCommand(UUID customerId, UpdateCustomerRequest request) {
        return new UpdateCustomerCommand(
                customerId,
                toCommandData(request),
                Optional.ofNullable(request.getPassword()).map(RawPassword::new),
                toDomain(request.getStatus()));
    }

    public static CustomerResponse toResponse(Customer customer) {
        Person person = customer.person();
        CustomerResponse response = new CustomerResponse()
                .customerId(customer.id())
                .status(toResponse(customer.status()));
        response.idNumber(person.idNumber())
                .name(person.name())
                .gender(toResponse(person.gender()))
                .age(person.age())
                .address(person.address())
                .phone(person.phone());
        return response;
    }

    public static CustomerPageResponse toResponse(CustomerPage page) {
        return new CustomerPageResponse()
                .page(page.page())
                .size(page.size())
                .totalItems(page.totalItems())
                .items(page.items().stream().map(CustomerRestMapper::toResponse).toList());
    }

    private static PersonCommandData toCommandData(CustomerDetails details) {
        return new PersonCommandData(
                details.getIdNumber(), details.getName(), Gender.valueOf(details.getGender().name()),
                details.getAge(), details.getAddress(), details.getPhone());
    }

    private static CustomerStatus toDomain(
            com.devsu.demo.customer.presentation.rest.generated.model.CustomerStatus status) {
        return CustomerStatus.valueOf(status.name());
    }

    private static com.devsu.demo.customer.presentation.rest.generated.model.CustomerStatus toResponse(
            CustomerStatus status) {
        return com.devsu.demo.customer.presentation.rest.generated.model.CustomerStatus.valueOf(status.name());
    }

    private static com.devsu.demo.customer.presentation.rest.generated.model.Gender toResponse(Gender gender) {
        return com.devsu.demo.customer.presentation.rest.generated.model.Gender.valueOf(gender.name());
    }
}
