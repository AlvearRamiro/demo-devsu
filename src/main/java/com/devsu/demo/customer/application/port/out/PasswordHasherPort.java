package com.devsu.demo.customer.application.port.out;

import com.devsu.demo.customer.domain.valueobject.RawPassword;

public interface PasswordHasherPort {

    String hash(RawPassword password);
}
