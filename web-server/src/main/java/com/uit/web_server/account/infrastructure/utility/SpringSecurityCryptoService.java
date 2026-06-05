package com.uit.web_server.account.infrastructure.utility;

import com.uit.web_server.account.application.port.CryptoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SpringSecurityCryptoService implements CryptoService {
    private final PasswordEncoder passwordEncoder;

    public SpringSecurityCryptoService(@Value("${spring.password.strength}") int strength) {
        passwordEncoder = new BCryptPasswordEncoder(strength);
    }

    @Override
    public String hash(String password) {
        return passwordEncoder.encode(password);
    }

    @Override
    public boolean matches(String barePassword, String hashedPassword) {
        return this.passwordEncoder.matches(barePassword, hashedPassword);
    }
}
