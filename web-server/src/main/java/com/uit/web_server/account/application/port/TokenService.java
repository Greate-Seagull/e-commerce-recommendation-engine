package com.uit.web_server.account.application.port;

import com.uit.web_server.account.domain.Role;

import java.util.Set;

public interface TokenService {
    String generate(String id, Set<Role> roles);
}
