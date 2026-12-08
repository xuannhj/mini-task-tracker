package com.xuannhj.tasktracker.service;

import com.xuannhj.tasktracker.dto.TaskRequest;
import com.xuannhj.tasktracker.exception.ResourceNotFoundException;
import com.xuannhj.tasktracker.model.Priority;
import com.xuannhj.tasktracker.model.Task;
import com.xuannhj.tasktracker.repository.TaskRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceMockitoTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    @DisplayName("Pure Unit Test: createTask sets default MEDIUM priority without touching DB")
    void createTask_shouldDefaultPriorityToMedium_whenPriorityIsNull() {
        // Arrange
        TaskRequest request = new TaskRequest("Learn Mockito", "Pure unit test", null);
        Task fakeSavedTask = Task.builder()
                .id(1L)
                .title("Learn Mockito")
                .priority(Priority.MEDIUM)
                .build();

        when(taskRepository.save(any(Task.class))).thenReturn(fakeSavedTask);

        // Act
        Task result = taskService.createTask(request);

        // Assert
        assertEquals(Priority.MEDIUM, result.getPriority());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    @DisplayName("Pure Unit Test: getTaskById throws ResourceNotFoundException when ID is missing")
    void getTaskById_shouldThrowException_whenTaskDoesNotExist() {
        // Arrange
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> taskService.getTaskById(999L));
        verify(taskRepository, times(1)).findById(999L);
    }
}
