// [AI] 2026-02-22 kxshi: 周任务 REST API 控制器
package com.taskmanager.controller;

import com.taskmanager.dto.TaskDTO;
import com.taskmanager.service.WeeklyTaskService;
import com.taskmanager.util.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 周任务 REST API 控制器
 */
@RestController
@RequestMapping("/api/weekly")
@RequiredArgsConstructor
public class WeeklyTaskController {

    private final WeeklyTaskService weeklyTaskService;

    /**
     * 获取周任务列表
     * GET /api/weekly?year=YYYY&week=WN
     */
    @GetMapping
    public ResponseEntity<List<TaskDTO>> getWeeklyTasks(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer week) {

        int[] currentWeek = DateUtils.currentWeek();
        int targetYear = year != null ? year : currentWeek[0];
        int targetWeek = week != null ? week : currentWeek[1];

        List<TaskDTO> tasks = weeklyTaskService.getWeeklyTasks(targetYear, targetWeek);
        return ResponseEntity.ok(tasks);
    }

    /**
     * 添加周任务
     * POST /api/weekly
     */
    @PostMapping
    public ResponseEntity<TaskDTO> addTask(@RequestBody Map<String, Object> request) {
        Integer year = (Integer) request.get("year");
        Integer week = (Integer) request.get("week");
        String title = (String) request.get("title");
        String priority = (String) request.getOrDefault("priority", "不紧急不重要");
        List<String> tags = (List<String>) request.get("tags");
        String description = (String) request.get("description");

        TaskDTO task = weeklyTaskService.addTask(year, week, title, priority, tags, description);
        return ResponseEntity.ok(task);
    }

    /**
     * 更新周任务
     * PUT /api/weekly/{taskId}
     */
    @PutMapping("/{taskId}")
    public ResponseEntity<TaskDTO> updateTask(
            @PathVariable String taskId,
            @RequestBody Map<String, Object> request) {

        String action = (String) request.get("action");

        if (action != null) {
            switch (action) {
                case "start":
                    return ResponseEntity.ok(weeklyTaskService.startTask(taskId));
                case "done":
                    return ResponseEntity.ok(weeklyTaskService.completeTask(taskId));
                case "cancel":
                    return ResponseEntity.ok(weeklyTaskService.cancelTask(taskId));
                case "progress":
                    Integer progress = (Integer) request.get("progress");
                    return ResponseEntity.ok(weeklyTaskService.updateProgress(taskId, progress));
                case "note":
                    String note = (String) request.get("note");
                    return ResponseEntity.ok(weeklyTaskService.addNote(taskId, note));
                case "priority":
                    String priority = (String) request.get("priority");
                    return ResponseEntity.ok(weeklyTaskService.updatePriority(taskId, priority));
                default:
                    return ResponseEntity.badRequest().build();
            }
        }

        TaskDTO taskDTO = new TaskDTO();
        if (request.containsKey("title")) taskDTO.setTitle((String) request.get("title"));
        if (request.containsKey("description")) taskDTO.setDescription((String) request.get("description"));
        if (request.containsKey("priority")) taskDTO.setPriority((String) request.get("priority"));
        if (request.containsKey("progress")) taskDTO.setProgress((Integer) request.get("progress"));
        if (request.containsKey("tags")) taskDTO.setTags((List<String>) request.get("tags"));
        if (request.containsKey("notes")) taskDTO.setNotes((String) request.get("notes"));

        return ResponseEntity.ok(weeklyTaskService.updateTask(taskId, taskDTO));
    }

    /**
     * 删除周任务
     * DELETE /api/weekly/{taskId}
     */
    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable String taskId) {
        weeklyTaskService.deleteTask(taskId);
        return ResponseEntity.noContent().build();
    }

    /**
     * 重新排序任务
     * PUT /api/weekly/reorder
     */
    @PutMapping("/reorder")
    public ResponseEntity<Void> reorderTasks(@RequestBody Map<String, Object> request) {
        Integer year = (Integer) request.get("year");
        Integer week = (Integer) request.get("week");
        List<String> taskIds = (List<String>) request.get("task_ids");
        weeklyTaskService.reorderTasks(year, week, taskIds);
        return ResponseEntity.ok().build();
    }

    /**
     * 添加周目标
     * POST /api/weekly/goals
     */
    @PostMapping("/goals")
    public ResponseEntity<Void> addGoal(@RequestBody Map<String, Object> request) {
        Integer year = (Integer) request.get("year");
        Integer week = (Integer) request.get("week");
        String description = (String) request.get("description");
        weeklyTaskService.addGoal(year, week, description);
        return ResponseEntity.ok().build();
    }

    /**
     * 更新周目标
     * PUT /api/weekly/goals/{index}
     */
    @PutMapping("/goals/{index}")
    public ResponseEntity<Void> updateGoal(
            @PathVariable Integer index,
            @RequestBody Map<String, Object> request) {

        Integer year = (Integer) request.get("year");
        Integer week = (Integer) request.get("week");
        String action = (String) request.get("action");

        if ("done".equals(action)) {
            weeklyTaskService.completeGoal(year, week, index);
        } else if ("undo".equals(action)) {
            weeklyTaskService.undoGoal(year, week, index);
        }

        return ResponseEntity.ok().build();
    }

    /**
     * 删除周目标
     * DELETE /api/weekly/goals/{index}
     */
    @DeleteMapping("/goals/{index}")
    public ResponseEntity<Void> deleteGoal(
            @PathVariable Integer index,
            @RequestParam Integer year,
            @RequestParam Integer week) {
        weeklyTaskService.deleteGoal(year, week, index);
        return ResponseEntity.noContent().build();
    }

    /**
     * 获取周目标列表
     * GET /api/weekly/goals?year=YYYY&week=WN
     */
    @GetMapping("/goals")
    public ResponseEntity<List<String>> getGoals(
            @RequestParam Integer year,
            @RequestParam Integer week) {
        List<String> goals = weeklyTaskService.getGoals(year, week);
        return ResponseEntity.ok(goals);
    }
}
