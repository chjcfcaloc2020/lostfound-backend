package com.chjcfcaloc2020.lostfound.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
        String fullName,

        @NotBlank(message = "Email không được để trống")
        @Email(message = "Email không hợp lệ")
        @Size(max = 255)
        String email,

        @NotBlank(message = "Mật khẩu không được để trống")
        @Size(min = 8, max = 72, message = "Mật khẩu phải từ 8 đến 72 ký tự")
        // ASCII in được (mã 0x20-0x7E): mỗi ký tự đúng 1 byte, đảm bảo không vượt giới hạn 72 byte của BCrypt
        @Pattern(regexp = "^[\\x20-\\x7E]*$",
                message = "Mật khẩu chỉ gồm chữ cái không dấu, chữ số và ký tự đặc biệt thông thường")
        String password
) {
    public RegisterRequest {
        email = trim(email);
        fullName = trim(fullName);
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }
}
