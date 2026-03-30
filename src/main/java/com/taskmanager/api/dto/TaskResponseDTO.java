package com.taskmanager.api.dto;

import com.taskmanager.api.domain.Task;
import com.taskmanager.api.domain.TaskStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record TaskResponseDTO(
        UUID id,
        String title,
        String description,
        LocalDateTime deadline,
        TaskStatus status,
        Boolean isPinned,
        String creatorName,
        String assigneeName
) {
    // Construtor mágico para facilitar a conversão
    public TaskResponseDTO(Task task) {
        this(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getDeadline(),
                task.getStatus(),
                task.getIsPinned(),
                task.getCreator().getName(),
                task.getAssignee().getName()
        );
    }
}