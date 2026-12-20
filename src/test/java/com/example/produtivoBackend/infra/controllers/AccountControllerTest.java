package com.example.produtivoBackend.infra.controllers;

import com.example.produtivoBackend.infra.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

import static org.junit.jupiter.api.Assertions.*;

@WebMvcTest(controllers = AccountController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = SecurityConfig.class))

class AccountControllerTest {

    @Test
    void login() {
    }

    @Test
    void registerUser() {
    }
}