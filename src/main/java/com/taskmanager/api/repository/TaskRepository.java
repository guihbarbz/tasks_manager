package com.taskmanager.api.repository;

import com.taskmanager.api.domain.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task, UUID> {

    // O que já tínhamos
    List<Task> findByAssigneeId(UUID assigneeId);

    // ==========================================
    // NOVA CONSULTA: TAREFAS VENCENDO HOJE
    // ==========================================
    @Query("SELECT t FROM Task t WHERE t.assignee.id = :userId " +
            "AND t.status != 'COMPLETED' " +
            "AND CAST(t.deadline AS date) = :today")
    List<Task> findTasksExpiringToday(@Param("userId") UUID userId, @Param("today") LocalDate today);
}