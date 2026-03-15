// [AI] 2026-02-22 kxshi: 日任务 REST API 控制器
package com.taskmanager.controller;

import com.taskmanager.dto.TaskDTO;
import com.taskmanager.service.DailyTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 日任务 REST API 控制器
 *
 * 兼容 Python Flask API 端点
 */
@RestController
@RequestMapping("/api/daily")
@RequiredArgsConstructor
public class DailyTaskController {

    private final DailyTaskService dailyTaskService;

    /**
     * 获取日任务列表
     * GET /api/daily?date=YYYY-MM-DD
     */
    @GetMapping
    public ResponseEntity<List<TaskDTO>> getDailyTasks(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        LocalDate targetDate = date != null ? date : LocalDate.now();
        List<TaskDTO> tasks = dailyTaskService.getDailyTasks(targetDate);
        return ResponseEntity.ok(tasks);
    }

    /**
     * 添加日任务
     * POST /api/daily
     */
    @PostMapping
    public ResponseEntity<TaskDTO> addTask(@RequestBody Map<String, Object> request) {
        LocalDate date = LocalDate.parse((String) request.get("date"));
        String title = (String) request.get("title");
        String priority = (String) request.getOrDefault("priority", "不紧急不重要");
        List<String> tags = (List<String>) request.get("tags");
        String description = (String) request.get("description");

        TaskDTO task = dailyTaskService.addTask(date, title, priority, tags, description);
        return ResponseEntity.ok(task);
    }

    /**
     * 更新日任务
     * PUT /api/daily/{taskId}
     */
    @PutMapping("/{taskId}")
    public ResponseEntity<TaskDTO> updateTask(
            @PathVariable String taskId,
            @RequestBody Map<String, Object> request) {

        String action = (String) request.get("action");

        if (action != null) {
            switch (action) {
                case "start":
                    return ResponseEntity.ok(dailyTaskService.startTask(taskId));
                case "done":
                    return ResponseEntity.ok(dailyTaskService.completeTask(taskId));
                case "cancel":
                    return ResponseEntity.ok(dailyTaskService.cancelTask(taskId));
                case "progress":
                    Integer progress = (Integer) request.get("progress");
                    return ResponseEntity.ok(dailyTaskService.updateProgress(taskId, progress));
                case "note":
                    String note = (String) request.get("note");
                    return ResponseEntity.ok(dailyTaskService.addNote(taskId, note));
                case "priority":
                    String priority = (String) request.get("priority");
                    return ResponseEntity.ok(dailyTaskService.updatePriority(taskId, priority));
                default:
                    return ResponseEntity.badRequest().build();
            }
        }

        // 通用更新
        TaskDTO taskDTO = new TaskDTO();
        if (request.containsKey("title")) taskDTO.setTitle((String) request.get("title"));
        if (request.containsKey("description")) taskDTO.setDescription((String) request.get("description"));
        if (request.containsKey("priority")) taskDTO.setPriority((String) request.get("priority"));
        if (request.containsKey("progress")) taskDTO.setProgress((Integer) request.get("progress"));
        if (request.containsKey("tags")) taskDTO.setTags((List<String>) request.get("tags"));
        if (request.containsKey("notes")) taskDTO.setNotes((String) request.get("notes"));

        return ResponseEntity.ok(dailyTaskService.updateTask(taskId, taskDTO));
    }

    /**
     * 删除日任务
     * DELETE /api/daily/{taskId}
     */
    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable String taskId) {
        dailyTaskService.deleteTask(taskId);
        return ResponseEntity.noContent().build();
    }

    /**
     * 重新排序任务
     * PUT /api/daily/reorder
     */
    @PutMapping("/reorder")
    public ResponseEntity<Void> reorderTasks(@RequestBody Map<String, Object> request) {
        LocalDate date = LocalDate.parse((String) request.get("date"));
        List<String> taskIds = (List<String>) request.get("task_ids");
        dailyTaskService.reorderTasks(date, taskIds);
        return ResponseEntity.ok().build();
    }
}
