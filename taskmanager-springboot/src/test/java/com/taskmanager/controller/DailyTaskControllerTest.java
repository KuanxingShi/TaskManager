// [AI] 2026-02-22 kxshi: 日任务 Controller 集成测试
package com.taskmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanager.domain.Task;
import com.taskmanager.domain.enums.Priority;
import com.taskmanager.domain.enums.TaskStatus;
import com.taskmanager.domain.enums.TaskType;
import com.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 日任务 Controller 集成测试
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DailyTaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private LocalDate testDate;

    @BeforeEach
    void setUp() {
        testDate = LocalDate.of(2026, 2, 22);
        taskRepository.deleteAll();
    }

    @Test
    void testGetDailyTasks() throws Exception {
        // Given
        Task task = createTestTask();
        taskRepository.save(task);

        // When & Then
        mockMvc.perform(get("/api/daily")
                        .param("date", testDate.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("测试任务")))
                .andExpect(jsonPath("$[0].priority", is("紧急重要")));
    }

    @Test
    void testAddTask() throws Exception {
        // Given
        Map<String, Object> request = new HashMap<>();
        request.put("date", testDate.toString());
        request.put("title", "新任务");
        request.put("priority", "紧急重要");
        request.put("description", "这是一个新任务");

        // When & Then
        mockMvc.perform(post("/api/daily")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("新任务")))
                .andExpect(jsonPath("$.priority", is("紧急重要")))
                .andExpect(jsonPath("$.id", notNullValue()));
    }

    @Test
    void testStartTask() throws Exception {
        // Given
        Task task = createTestTask();
        task = taskRepository.save(task);

        Map<String, Object> request = new HashMap<>();
        request.put("action", "start");

        // When & Then
        mockMvc.perform(put("/api/daily/" + task.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("IN_PROGRESS")));
    }

    @Test
    void testCompleteTask() throws Exception {
        // Given
        Task task = createTestTask();
        task = taskRepository.save(task);

        Map<String, Object> request = new HashMap<>();
        request.put("action", "done");

        // When & Then
        mockMvc.perform(put("/api/daily/" + task.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("DONE")))
                .andExpect(jsonPath("$.progress", is(100)));
    }

    @Test
    void testUpdateProgress() throws Exception {
        // Given
        Task task = createTestTask();
        task = taskRepository.save(task);

        Map<String, Object> request = new HashMap<>();
        request.put("action", "progress");
        request.put("progress", 50);

        // When & Then
        mockMvc.perform(put("/api/daily/" + task.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.progress", is(50)))
                .andExpect(jsonPath("$.status", is("IN_PROGRESS"))); // 自动转换
    }

    @Test
    void testAddNote() throws Exception {
        // Given
        Task task = createTestTask();
        task = taskRepository.save(task);

        Map<String, Object> request = new HashMap<>();
        request.put("action", "note");
        request.put("note", "重要备注");

        // When & Then
        mockMvc.perform(put("/api/daily/" + task.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void testDeleteTask() throws Exception {
        // Given
        Task task = createTestTask();
        task = taskRepository.save(task);

        // When & Then
        mockMvc.perform(delete("/api/daily/" + task.getId()))
                .andExpect(status().isNoContent());

        // Verify deletion
        assertFalse(taskRepository.existsById(task.getId()));
    }

    @Test
    void testUpdatePriority() throws Exception {
        // Given
        Task task = createTestTask();
        task = taskRepository.save(task);

        Map<String, Object> request = new HashMap<>();
        request.put("action", "priority");
        request.put("priority", "不紧急重要");

        // When & Then
        mockMvc.perform(put("/api/daily/" + task.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.priority", is("不紧急重要")));
    }

    private Task createTestTask() {
        return Task.builder()
                .title("测试任务")
                .priority(Priority.URGENT_IMPORTANT)
                .status(TaskStatus.TODO)
                .progress(0)
                .taskType(TaskType.DAILY)
                .taskDate(testDate)
                .displayOrder(1)
                .build();
    }

    private void assertFalse(boolean existsById) {
        org.junit.jupiter.api.Assertions.assertFalse(existsById);
    }
}
