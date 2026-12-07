package com.example.produtivoBackend.domain.users.DTOs;

import java.util.UUID;

public record RequestResetPasswordValidateCode(UUID resetToken, String codeProvideByUser) {
}
