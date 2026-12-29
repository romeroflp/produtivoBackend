package com.example.produtivoBackend.domain.users.DTOs;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserLoginResponseDTO(UUID id, String name, String email,String accessToken, String refreshToken, LocalDateTime createdIn) {
}
