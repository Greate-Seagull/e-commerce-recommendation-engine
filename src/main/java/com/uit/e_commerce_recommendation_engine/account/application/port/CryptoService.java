package com.uit.e_commerce_recommendation_engine.account.application.port;

public interface CryptoService {
    String hash(String password);

    boolean matches(String barePassword, String hashedPassword);
}
