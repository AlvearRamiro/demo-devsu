package com.devsu.demo.customer.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.devsu.demo.customer.domain.exception.InvalidCustomerException;
import org.junit.jupiter.api.Test;

class RawPasswordTest {

    private static final String TOO_SHORT = "Password must have at least 8 characters";
    private static final String TOO_LONG = "Password must not exceed 72 bytes";

    @Test
    void rejectsANullPassword() {
        assertThatThrownBy(() -> new RawPassword(null))
                .isInstanceOf(InvalidCustomerException.class)
                .hasMessage(TOO_SHORT);
    }

    @Test
    void rejectsBlankPasswords() {
        assertThatThrownBy(() -> new RawPassword(""))
                .isInstanceOf(InvalidCustomerException.class)
                .hasMessage(TOO_SHORT);
        assertThatThrownBy(() -> new RawPassword(" ".repeat(8)))
                .isInstanceOf(InvalidCustomerException.class)
                .hasMessage(TOO_SHORT);
    }

    @Test
    void requiresAtLeastEightCharacters() {
        assertThatThrownBy(() -> new RawPassword("a".repeat(7)))
                .isInstanceOf(InvalidCustomerException.class)
                .hasMessage(TOO_SHORT);
        assertThat(new RawPassword("a".repeat(8)).value()).isEqualTo("a".repeat(8));
    }

    @Test
    void allowsAtMostSeventyTwoBytes() {
        assertThat(new RawPassword("a".repeat(72)).value()).isEqualTo("a".repeat(72));
        assertThatThrownBy(() -> new RawPassword("a".repeat(73)))
                .isInstanceOf(InvalidCustomerException.class)
                .hasMessage(TOO_LONG);
    }

    @Test
    void neverPrintsThePassword() {
        assertThat(new RawPassword("secret-password").toString()).doesNotContain("secret-password");
    }
}
