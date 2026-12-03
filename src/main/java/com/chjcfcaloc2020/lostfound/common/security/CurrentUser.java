package com.chjcfcaloc2020.lostfound.common.security;

import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Objects;
import java.util.UUID;

public final class CurrentUser {

    private CurrentUser() {}

    public static UUID id(Jwt jwt) {
        if (jwt == null) {
            throw new IllegalStateException("Endpoint yêu cầu xác thực nhưng không có JWT");
        }
        return UUID.fromString(Objects.requireNonNull(jwt.getSubject()));
    }
}
