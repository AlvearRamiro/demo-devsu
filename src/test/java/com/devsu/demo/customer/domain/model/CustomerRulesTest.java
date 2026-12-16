package com.devsu.demo.customer.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.devsu.demo.customer.domain.enums.Gender;
import com.devsu.demo.customer.domain.exception.InvalidCustomerException;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CustomerRulesTest {

    private static final String ID_NUMBER = "0912345678";

    @Test
    void keepsLeadingZerosInTheIdNumber() {
        assertThat(personWith(ID_NUMBER, 30).idNumber()).isEqualTo("0912345678");
    }

    @Test
    void rejectsIdNumbersThatAreNotNumeric() {
        assertThatThrownBy(() -> personWith("AB12345", 30)).isInstanceOf(InvalidCustomerException.class);
        assertThatThrownBy(() -> personWith(null, 30)).isInstanceOf(InvalidCustomerException.class);
    }

    @Test
    void rejectsImpossibleAges() {
        assertThatThrownBy(() -> personWith(ID_NUMBER, -1)).isInstanceOf(InvalidCustomerException.class);
        assertThatThrownBy(() -> personWith(ID_NUMBER, 151)).isInstanceOf(InvalidCustomerException.class);
    }

    @Test
    void requiresAName() {
        for (String name : new String[] {null, "", "   "}) {
            assertThatThrownBy(() -> personWith(name, "+573119876543"))
                    .isInstanceOf(InvalidCustomerException.class)
                    .hasMessage("Name is required");
        }
    }

    @Test
    void acceptsAPhoneInInternationalFormat() {
        assertThat(personWith("Ana", "+573119876543").phone()).isEqualTo("+573119876543");
    }

    @Test
    void rejectsPhonesThatAreNotInInternationalFormat() {
        for (String phone : new String[] {
                null, "", "3119876543", "+57 311 987 6543", "+57311abc6543", "+0573119876543", "+5731198", "+5731198765432109"}) {
            assertThatThrownBy(() -> personWith("Ana", phone))
                    .as("phone %s", phone)
                    .isInstanceOf(InvalidCustomerException.class)
                    .hasMessage("Phone must look like +573119876543");
        }
    }

    private static Person personWith(String idNumber, int age) {
        return new Person(UUID.randomUUID(), idNumber, "Ana", Gender.FEMALE, age, "Main St 1", "+593999999999");
    }

    private static Person personWith(String name, String phone) {
        return new Person(UUID.randomUUID(), ID_NUMBER, name, Gender.FEMALE, 30, "Main St 1", phone);
    }
}
