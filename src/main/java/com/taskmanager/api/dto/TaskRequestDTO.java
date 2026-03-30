package com.taskmanager.api.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record TaskRequestDTO(
        @NotBlank(message = "O título é obrigatório")
        String title,

        String description,

        @NotNull(message = "O prazo é obrigatório")
        @Future(message = "O prazo deve ser uma data no futuro")
        LocalDateTime deadline,

        @NotNull(message = "O ID do criador é obrigatório")
        UUID creatorId,

        @NotNull(message = "O ID do responsável é obrigatório")
        UUID assigneeId
) {
}