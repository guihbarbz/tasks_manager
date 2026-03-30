package com.taskmanager.api.dto;

import com.taskmanager.api.domain.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserRegistrationDTO(
        @NotBlank
        String name,

        @NotBlank
        String username, // Era email, agora é username

        @NotBlank
        String password,

        @NotNull
        UserRole role
) {
}