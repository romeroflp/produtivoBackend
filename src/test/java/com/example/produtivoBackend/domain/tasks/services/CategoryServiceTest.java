package com.example.produtivoBackend.domain.tasks.services;

import com.example.produtivoBackend.domain.exceptions.domainExceptions.InvalidCategoryOrNotExistException;
import com.example.produtivoBackend.domain.tasks.DTOs.CategoryRequestDTO;
import com.example.produtivoBackend.domain.tasks.entity.Category;
import com.example.produtivoBackend.domain.users.entities.UserRoles;
import com.example.produtivoBackend.domain.users.entities.Users;
import com.example.produtivoBackend.infra.repository.CategoryRepository;
import com.example.produtivoBackend.infra.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private UserRepository userRepo;

    @Mock
    private CategoryRepository catRepo;

    @InjectMocks
    private CategoryService catService;

    private Category cat;
    private Category cat2;

    private final Authentication auth = new UsernamePasswordAuthenticationToken("felipe@email.com", null);

    @BeforeEach
    void setUp(){
        Users user = new Users(UUID.randomUUID(), "Felipe", "felipe@email.com ", "12345678", UserRoles.USER, LocalDateTime.now());
        cat = new Category(1L,"Pintar", null,"#00000");
        cat2 = new Category(2L,"Escalada", null,"#11111");
    }

    @Test
    void updateCategory() {
        when(catRepo.findAll()).thenReturn(List.of(cat, cat2));
        CategoryRequestDTO request = new CategoryRequestDTO(cat.getId(), "Bicicleta", cat.getColorIcon());
        InvalidCategoryOrNotExistException ex =  assertThrows(InvalidCategoryOrNotExistException.class,
                () -> catService.updateCategory(request, auth));
        assertEquals("Não foi possível atualizar essa categoria.", ex.getMessage());
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }



}