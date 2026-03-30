package com.taskmanager.api.dto;

import jakarta.validation.constraints.NotBlank;

public record TaskCompletionDTO(
        @NotBlank(message = "O relatório de conclusão é obrigatório e não pode estar em branco.")
        String reportContent
) {
}