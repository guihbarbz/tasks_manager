package com.taskmanager.api.service;

import com.taskmanager.api.domain.BusinessException;
import com.taskmanager.api.domain.User;
import com.taskmanager.api.domain.UserRole;
import com.taskmanager.api.dto.TaskRequestDTO;
import com.taskmanager.api.repository.TaskRepository;
import com.taskmanager.api.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class) // Ativa o Mockito para criar os "dublês"
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskService taskService; // Injeta os mocks acima dentro do service real

    @Test
    @DisplayName("Deveria lançar exceção quando funcionário tenta criar tarefa para outro usuário")
    void createTaskCase1() {
        // ARRANGE (Organizar os dados do teste)
        UUID creatorId = UUID.randomUUID();
        UUID otherId = UUID.randomUUID();

        User creator = new User();
        creator.setId(creatorId);
        creator.setRole(UserRole.EMPLOYEE);

        User otherUser = new User();
        otherUser.setId(otherId);

        TaskRequestDTO data = new TaskRequestDTO(
                "Titulo Teste",
                "Desc",
                LocalDateTime.now().plusDays(1),
                creatorId,
                otherId
        );

        // Ensinamos os mocks como se comportar
        when(userRepository.findById(creatorId)).thenReturn(Optional.of(creator));
        when(userRepository.findById(otherId)).thenReturn(Optional.of(otherUser));

        // ACT & ASSERT (Agir e Validar)
        // Esperamos que ao chamar o método, uma BusinessException seja lançada
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            taskService.createTask(data);
        });

        // Validamos se a mensagem do erro está correta
        assertEquals("Acesso Negado: Funcionários só podem criar e designar tarefas para si mesmos.", exception.getMessage());
    }

    @Test
    @DisplayName("Deveria criar tarefa com sucesso quando o criador for um Chefe")
    void createTaskCase2() {
        // ARRANGE
        UUID bossId = UUID.randomUUID();
        UUID employeeId = UUID.randomUUID();

        User boss = new User();
        boss.setId(bossId);
        boss.setRole(UserRole.BOSS);

        User employee = new User();
        employee.setId(employeeId);

        TaskRequestDTO data = new TaskRequestDTO(
                "Relatório Bancário",
                "Análise de risco trimestral",
                LocalDateTime.now().plusDays(2),
                bossId,
                employeeId
        );

        // Ensinamos os mocks
        when(userRepository.findById(bossId)).thenReturn(Optional.of(boss));
        when(userRepository.findById(employeeId)).thenReturn(Optional.of(employee));

        // ACT
        // Aqui não esperamos exceção, então apenas chamamos o método
        taskService.createTask(data);

        // ASSERT
        // Verificamos se o método repository.save() foi chamado exatamente 1 vez
        org.mockito.Mockito.verify(taskRepository, org.mockito.Mockito.times(1)).save(org.mockito.Mockito.any());
    }
}
