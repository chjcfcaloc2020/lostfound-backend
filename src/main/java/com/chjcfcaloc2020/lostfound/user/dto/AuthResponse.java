package com.chjcfcaloc2020.lostfound.user.dto;

public record AuthResponse(String accessToken, String tokenType, long expiresAt) {

    private static final String BEARER = "Bearer";

    public static AuthResponse bearer(String accessToken, long expiresAt) {
        return new AuthResponse(accessToken, BEARER, expiresAt);
    }
}
