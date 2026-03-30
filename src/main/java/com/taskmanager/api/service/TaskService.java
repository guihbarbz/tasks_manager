package com.taskmanager.api.service;

import com.taskmanager.api.domain.*;
import com.taskmanager.api.dto.DailyAlertDTO;
import com.taskmanager.api.dto.TaskCompletionDTO;
import com.taskmanager.api.dto.TaskRequestDTO;
import com.taskmanager.api.dto.TaskResponseDTO;
import com.taskmanager.api.repository.TaskReportRepository;
import com.taskmanager.api.repository.TaskRepository;
import com.taskmanager.api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskReportRepository taskReportRepository;

    public void createTask(TaskRequestDTO data) {
        User creator = userRepository.findById(data.creatorId())
                .orElseThrow(() -> new RuntimeException("Usuário criador não encontrado."));

        User assignee = userRepository.findById(data.assigneeId())
                .orElseThrow(() -> new RuntimeException("Usuário responsável não encontrado."));

        if (creator.getRole() == UserRole.EMPLOYEE) {
            if (!creator.getId().equals(assignee.getId())) {
                throw new BusinessException("Acesso Negado: Funcionários só podem criar e designar tarefas para si mesmos.");
            }
        }

        Task newTask = new Task();
        newTask.setTitle(data.title());
        newTask.setDescription(data.description());
        newTask.setDeadline(data.deadline());
        newTask.setStatus(TaskStatus.PENDING);
        newTask.setCreator(creator);
        newTask.setAssignee(assignee);

        taskRepository.save(newTask);
    }

    public List<TaskResponseDTO> listTasks(UUID requesterId) {
        User requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado."));

        List<Task> tasks;

        if (requester.getRole() == UserRole.BOSS) {
            tasks = taskRepository.findAll();
        } else {
            tasks = taskRepository.findByAssigneeId(requesterId);
        }

        return tasks.stream()
                .map(TaskResponseDTO::new)
                .collect(Collectors.toList());
    }

    // ==========================================
    // 3. MÉTODO DE ALERTA DIÁRIO
    // ==========================================
    public DailyAlertDTO checkDailyExpiringTasks(UUID userId) {

        // 1. Busca quais tarefas do usuário estão vencendo exatamente hoje
        LocalDate today = LocalDate.now();
        List<Task> expiringTasks = taskRepository.findTasksExpiringToday(userId, today);

        int count = expiringTasks.size();

        // 2. Se não tiver nada vencendo, retorna um alerta tranquilo
        if (count == 0) {
            return new DailyAlertDTO(
                    "Bom dia! Você não tem tarefas vencendo hoje.",
                    0,
                    false,
                    List.of()
            );
        }

        // 3. Se tiver, montamos a lista e avisamos/perguntamos se ele quer fixar
        List<TaskResponseDTO> dtoList = expiringTasks.stream()
                .map(TaskResponseDTO::new)
                .collect(Collectors.toList());

        return new DailyAlertDTO(
                "Atenção! Você tem " + count + " tarefa(s) vencendo hoje. Deseja fixá-las no topo para priorização?",
                count,
                true,
                dtoList
        );
    }

    // ==========================================
    // 4. MÉTODO PARA FIXAR TAREFAS VENCENDO
    // ==========================================
    public void pinExpiringTasksToday(UUID userId) {

        LocalDate today = LocalDate.now();
        List<Task> expiringTasks = taskRepository.findTasksExpiringToday(userId, today);

        if (expiringTasks.isEmpty()) {
            throw new BusinessException("Você não tem nenhuma tarefa vencendo hoje para fixar.");
        }

        // Percorre a lista e muda o status de todas para fixado
        expiringTasks.forEach(task -> task.setIsPinned(true));

        // Salva a lista inteira no banco de dados com uma única transação otimizada
        taskRepository.saveAll(expiringTasks);
    }

    // ==========================================
    // 5. MÉTODO DE CONCLUIR TAREFA COM RELATÓRIO
    // ==========================================
    public void completeTask(UUID taskId, UUID requesterId, TaskCompletionDTO data) {

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new BusinessException("Tarefa não encontrada."));

        User requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new BusinessException("Usuário não encontrado."));

        // Regra de Autorização: O funcionário só pode fechar a própria tarefa (O chefe pode fechar qualquer uma)
        if (requester.getRole() == UserRole.EMPLOYEE && !task.getAssignee().getId().equals(requesterId)) {
            throw new BusinessException("Acesso Negado: Você só pode concluir suas próprias tarefas.");
        }

        // Regra de Integridade: Não permite reabrir ou duplicar relatórios
        if (task.getStatus() == TaskStatus.COMPLETED) {
            throw new BusinessException("Esta tarefa já foi concluída anteriormente.");
        }

        // 1. Cria e salva o relatório
        TaskReport report = new TaskReport();
        report.setTask(task);
        report.setContent(data.reportContent());
        taskReportRepository.save(report);

        // 2. Atualiza o status da tarefa principal
        task.setStatus(TaskStatus.COMPLETED);
        taskRepository.save(task);
    }
}