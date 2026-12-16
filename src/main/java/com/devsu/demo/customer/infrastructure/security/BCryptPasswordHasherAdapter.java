package com.devsu.demo.customer.infrastructure.security;

import com.devsu.demo.customer.application.port.out.PasswordHasherPort;
import com.devsu.demo.customer.domain.valueobject.RawPassword;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
class BCryptPasswordHasherAdapter implements PasswordHasherPort {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public String hash(RawPassword password) {
        return encoder.encode(password.value());
    }
}
