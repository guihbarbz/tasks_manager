package com.taskmanager.api.dto;

import java.util.List;

public record DailyAlertDTO(
        String message,
        int expiringCount,
        boolean needsPrioritization,
        List<TaskResponseDTO> tasksToPin
) {
}