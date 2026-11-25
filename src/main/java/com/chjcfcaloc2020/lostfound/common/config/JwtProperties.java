package com.chjcfcaloc2020.lostfound.common.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.time.DurationMax;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(

        @NotBlank
        String secretBase64,

        @NotBlank
        @DefaultValue("lostfound")
        String issuer,


        @NotNull
        @DurationMin(minutes = 1, message = "Thời hạn access token phải từ 1 phút trở lên")
        @DurationMax(days = 1, message = "Thời hạn access token không được quá 1 ngày")
        @DefaultValue("30m")
        Duration accessTokenTtl
) {
}
