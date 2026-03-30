package com.taskmanager.api.controller;

import com.taskmanager.api.dto.DailyAlertDTO;
import com.taskmanager.api.dto.TaskCompletionDTO;
import com.taskmanager.api.dto.TaskRequestDTO;
import com.taskmanager.api.dto.TaskResponseDTO;
import com.taskmanager.api.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @PostMapping
    @Transactional
    public ResponseEntity<Void> createTask(@RequestBody @Valid TaskRequestDTO data) {
        taskService.createTask(data);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<List<TaskResponseDTO>> listTasks(@RequestHeader("User-Id") UUID requesterId) {
        var tasks = taskService.listTasks(requesterId);
        return ResponseEntity.ok(tasks);
    }

    // ==========================================
    // 3. ROTA DO ALERTA DIÁRIO (GET)
    // ==========================================
    @GetMapping("/daily-alert")
    public ResponseEntity<DailyAlertDTO> getDailyAlert(@RequestHeader("User-Id") UUID userId) {
        var alert = taskService.checkDailyExpiringTasks(userId);
        return ResponseEntity.ok(alert);
    }

    // ==========================================
    // 4. ROTA PARA FIXAR TAREFAS (PATCH)
    // ==========================================
    @PatchMapping("/pin-expiring")
    @Transactional
    public ResponseEntity<Void> pinExpiringTasks(@RequestHeader("User-Id") UUID userId) {
        taskService.pinExpiringTasksToday(userId);
        return ResponseEntity.ok().build();
    }

    // ==========================================
    // 5. ROTA PARA CONCLUIR TAREFA (PATCH)
    // ==========================================
    @PatchMapping("/{id}/complete")
    @Transactional
    public ResponseEntity<Void> completeTask(
            @PathVariable("id") UUID taskId,
            @RequestHeader("User-Id") UUID requesterId,
            @RequestBody @Valid TaskCompletionDTO data) {

        taskService.completeTask(taskId, requesterId, data);
        return ResponseEntity.ok().build();
    }
}