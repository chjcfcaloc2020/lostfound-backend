package com.chjcfcaloc2020.lostfound.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI lostFoundOpenAPI() {
        return new OpenAPI()
                .info(
                        new Info()
                                .title("AI Lost & Found API")
                                .description(
                                        "AI-powered Lost and Found Management System"
                                )
                                .version("v1.0.0")
                );
    }
}