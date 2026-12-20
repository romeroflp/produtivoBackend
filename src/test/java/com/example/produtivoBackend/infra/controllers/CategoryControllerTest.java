package com.example.produtivoBackend.infra.controllers;

import com.example.produtivoBackend.domain.exceptions.domainExceptions.InvalidCategoryOrNotExistException;
import com.example.produtivoBackend.domain.tasks.DTOs.CategoryRequestDTO;
import com.example.produtivoBackend.domain.tasks.DTOs.CategoryResponseDTO;
import com.example.produtivoBackend.domain.tasks.services.CategoryService;
import com.example.produtivoBackend.infra.security.SecurityConfig;
import com.example.produtivoBackend.infra.security.SecurityFilter;
import org.apache.tomcat.util.http.parser.Authorization;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(controllers = CategoryController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = SecurityConfig.class))

@AutoConfigureMockMvc(addFilters = false)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CategoryService catService;

    private final Authentication auth = new UsernamePasswordAuthenticationToken("felipe@email.com", null);


    @Test
    @DisplayName("POST Deve retornar 201 e a categoria criada.")
    void createCategoryAndReturn201() throws Exception {
        CategoryRequestDTO request = new CategoryRequestDTO("Estudos", "#FFFFFF");
        UUID userId = UUID.randomUUID();
        CategoryResponseDTO responseDTO = new CategoryResponseDTO(21L ,request.name(), userId, request.colorIcon());

        when(catService.createCategories(eq(request), any(Authentication.class))).thenReturn(responseDTO);

        mockMvc.perform(post("/api/categories/save")
                    .principal(auth)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Estudos"))
                .andExpect(jsonPath("$.id").value(21))
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.colorIcon").value("#FFFFFF"));

        verify(catService, times(1)).createCategories(eq(request), any(Authentication.class));
    }


}