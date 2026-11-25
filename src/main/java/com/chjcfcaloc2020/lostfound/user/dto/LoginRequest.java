package com.chjcfcaloc2020.lostfound.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LoginRequest(

        @NotBlank(message = "Email không được để trống")
        @Email(message = "Email không hợp lệ")
        String email,

        @NotBlank(message = "Mật khẩu không được để trống")
        @Size(max = 72, message = "Mật khẩu không hợp lệ")
        @Pattern(regexp = "^[\\x20-\\x7E]*$", message = "Mật khẩu không hợp lệ")
        String password
) {
    public LoginRequest {
        email = email == null ? null : email.trim();
    }
}
