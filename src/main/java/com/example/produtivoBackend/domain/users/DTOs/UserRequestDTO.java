package com.example.produtivoBackend.domain.users.DTOs;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRequestDTO(String name,
                             String email,
                             @Size(min = 8, message = "A senha deve conter no mínimo 8 caracteres.")
                             @Pattern(regexp = "^(?=.*\\d)(?=.*[^a-zA-Z0-9]).+$",
                             message = "A senha deve conter 1 número e 1 caractere especial.")
                             String password) {

}
