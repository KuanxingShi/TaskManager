// [AI] 2026-02-22 kxshi: 日任务服务单元测试
package com.taskmanager.service;

import com.taskmanager.domain.Task;
import com.taskmanager.domain.enums.Priority;
import com.taskmanager.domain.enums.TaskStatus;
import com.taskmanager.domain.enums.TaskType;
import com.taskmanager.dto.TaskDTO;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.service.impl.DailyTaskServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 日任务服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class DailyTaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private DailyTaskServiceImpl dailyTaskService;

    private LocalDate testDate;
    private Task testTask;

    @BeforeEach
    void setUp() {
        testDate = LocalDate.of(2026, 2, 22);
        ReflectionTestUtils.setField(dailyTaskService, "dailyLookbackDays", 30);

        testTask = Task.builder()
                .id("abc12345")
                .title("测试任务")
                .priority(Priority.URGENT_IMPORTANT)
                .status(TaskStatus.TODO)
                .progress(0)
                .taskType(TaskType.DAILY)
                .taskDate(testDate)
                .displayOrder(1)
                .build();
    }

    @Test
    void testGetDailyTasks() {
        // Given
        List<Task> currentTasks = Arrays.asList(testTask);
        when(taskRepository.findByTaskTypeAndTaskDateOrderByDisplayOrderAsc(TaskType.DAILY, testDate))
                .thenReturn(currentTasks);
        when(taskRepository.findIncompleteDailyTasks(any(), any()))
                .thenReturn(Arrays.asList());
        when(taskRepository.findDelayedCompletedDailyTasks(any(), any()))
                .thenReturn(Arrays.asList());

        // When
        List<TaskDTO> result = dailyTaskService.getDailyTasks(testDate);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("测试任务", result.get(0).getTitle());
        assertEquals(Priority.URGENT_IMPORTANT.getDisplayName(), result.get(0).getPriority());

        verify(taskRepository).findByTaskTypeAndTaskDateOrderByDisplayOrderAsc(TaskType.DAILY, testDate);
    }

    @Test
    void testAddTask() {
        // Given
        when(taskRepository.findByTaskTypeAndTaskDateOrderByDisplayOrderAsc(TaskType.DAILY, testDate))
                .thenReturn(Arrays.asList());
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        // When
        TaskDTO result = dailyTaskService.addTask(
                testDate,
                "测试任务",
                "紧急重要",
                Arrays.asList("测试"),
                "这是一个测试任务"
        );

        // Then
        assertNotNull(result);
        assertEquals("测试任务", result.getTitle());
        assertEquals("紧急重要", result.getPriority());

        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void testStartTask() {
        // Given
        when(taskRepository.findById("abc12345")).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        // When
        TaskDTO result = dailyTaskService.startTask("abc12345");

        // Then
        assertNotNull(result);
        verify(taskRepository).findById("abc12345");
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void testCompleteTask() {
        // Given
        when(taskRepository.findById("abc12345")).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task savedTask = invocation.getArgument(0);
            assertEquals(TaskStatus.DONE, savedTask.getStatus());
            assertEquals(100, savedTask.getProgress());
            return savedTask;
        });

        // When
        TaskDTO result = dailyTaskService.completeTask("abc12345");

        // Then
        assertNotNull(result);
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void testUpdateProgress() {
        // Given
        when(taskRepository.findById("abc12345")).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        TaskDTO result = dailyTaskService.updateProgress("abc12345", 50);

        // Then
        assertNotNull(result);
        assertEquals(50, result.getProgress());
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void testUpdateProgressInvalidValue() {
        // When/Then
        assertThrows(IllegalArgumentException.class, () -> {
            dailyTaskService.updateProgress("abc12345", 101);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            dailyTaskService.updateProgress("abc12345", -1);
        });
    }

    @Test
    void testDeleteTask() {
        // Given
        when(taskRepository.existsById("abc12345")).thenReturn(true);

        // When
        dailyTaskService.deleteTask("abc12345");

        // Then
        verify(taskRepository).deleteById("abc12345");
    }

    @Test
    void testDeleteNonExistentTask() {
        // Given
        when(taskRepository.existsById("abc12345")).thenReturn(false);

        // When/Then
        assertThrows(IllegalArgumentException.class, () -> {
            dailyTaskService.deleteTask("abc12345");
        });
    }

    @Test
    void testAddNote() {
        // Given
        when(taskRepository.findById("abc12345")).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        TaskDTO result = dailyTaskService.addNote("abc12345", "新增备注");

        // Then
        assertNotNull(result);
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void testUpdatePriority() {
        // Given
        when(taskRepository.findById("abc12345")).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        TaskDTO result = dailyTaskService.updatePriority("abc12345", "不紧急重要");

        // Then
        assertNotNull(result);
        assertEquals("不紧急重要", result.getPriority());
        verify(taskRepository).save(any(Task.class));
    }
}
