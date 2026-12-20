package com.example.produtivoBackend.domain.users.DTOs;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record RequestResetPasswordConfirm(UUID resetToken,
                                          @NotBlank
                                          @Size(max = 12, min = 8)
                                          String newPassword,
                                          @NotBlank
                                          @Size(max = 12, min = 8)
                                          String confirmNewPassword) {
}
