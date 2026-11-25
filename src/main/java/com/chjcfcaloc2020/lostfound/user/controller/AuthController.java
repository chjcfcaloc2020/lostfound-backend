package com.chjcfcaloc2020.lostfound.user.controller;

import com.chjcfcaloc2020.lostfound.user.dto.AuthResponse;
import com.chjcfcaloc2020.lostfound.user.dto.LoginRequest;
import com.chjcfcaloc2020.lostfound.user.dto.RegisterRequest;
import com.chjcfcaloc2020.lostfound.user.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
