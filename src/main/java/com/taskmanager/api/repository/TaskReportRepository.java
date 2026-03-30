package com.taskmanager.api.repository;

import com.taskmanager.api.domain.TaskReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TaskReportRepository extends JpaRepository<TaskReport, UUID> {
}