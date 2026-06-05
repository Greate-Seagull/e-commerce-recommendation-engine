package com.uit.web_server.account.application.port;

public interface CryptoService {
    String hash(String password);

    boolean matches(String barePassword, String hashedPassword);
}
