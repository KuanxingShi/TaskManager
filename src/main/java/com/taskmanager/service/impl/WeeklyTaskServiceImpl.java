// [AI] 2026-02-22 kxshi: 周任务服务实现
package com.taskmanager.service.impl;

import com.taskmanager.domain.Task;
import com.taskmanager.domain.WeeklyGoal;
import com.taskmanager.domain.enums.Priority;
import com.taskmanager.domain.enums.TaskStatus;
import com.taskmanager.domain.enums.TaskType;
import com.taskmanager.dto.TaskDTO;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.repository.WeeklyGoalRepository;
import com.taskmanager.service.WeeklyTaskService;
import com.taskmanager.util.DateUtils;
import com.taskmanager.util.TaskMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 周任务服务实现
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WeeklyTaskServiceImpl implements WeeklyTaskService {

    private final TaskRepository taskRepository;
    private final WeeklyGoalRepository weeklyGoalRepository;

    @Value("${taskmanager.carryover.weekly-lookback-weeks:4}")
    private int weeklyLookbackWeeks;

    @Override
    @Transactional(readOnly = true)
    public List<TaskDTO> getWeeklyTasks(int year, int week) {
        // 1. 获取当前周的任务
        List<Task> currentTasks = taskRepository.findByTaskTypeAndTaskYearAndTaskWeekOrderByDisplayOrderAsc(
                TaskType.WEEKLY, year, week);

        // 2. 获取遗留任务
        int[] lookbackWeek = DateUtils.getWeeksAgo(year, week, weeklyLookbackWeeks);
        List<Task> incompleteTasks = taskRepository.findIncompleteWeeklyTasks(
                lookbackWeek[0], lookbackWeek[1], year, week);

        // 3. 合并任务列表
        List<TaskDTO> result = new ArrayList<>();

        currentTasks.forEach(task -> {
            TaskDTO dto = TaskMapper.toDTO(task);
            dto.setCarryover(false);
            result.add(dto);
        });

        incompleteTasks.forEach(task -> {
            TaskDTO dto = TaskMapper.toDTO(task);
            dto.setCarryover(true);
            result.add(dto);
        });

        return result;
    }

    @Override
    @Transactional
    public TaskDTO addTask(int year, int week, String title, String priority,
                           List<String> tags, String description) {
        List<Task> existingTasks = taskRepository.findByTaskTypeAndTaskYearAndTaskWeekOrderByDisplayOrderAsc(
                TaskType.WEEKLY, year, week);
        int maxOrder = existingTasks.stream()
                .mapToInt(t -> t.getDisplayOrder() != null ? t.getDisplayOrder() : 0)
                .max()
                .orElse(0);

        Task task = Task.builder()
                .title(title)
                .description(description)
                .priority(Priority.fromDisplayName(priority))
                .status(TaskStatus.TODO)
                .progress(0)
                .taskType(TaskType.WEEKLY)
                .taskYear(year)
                .taskWeek(week)
                .displayOrder(maxOrder + 1)
                .build();

        if (tags != null && !tags.isEmpty()) {
            task.setTagList(tags);
        }

        task = taskRepository.save(task);
        log.info("添加周任务: {} ({}-W{})", task.getTitle(), year, week);

        return TaskMapper.toDTO(task);
    }

    @Override
    @Transactional
    public void deleteTask(String taskId) {
        taskRepository.deleteById(taskId);
        log.info("删除任务: {}", taskId);
    }

    @Override
    @Transactional
    public TaskDTO startTask(String taskId) {
        Task task = getTaskOrThrow(taskId);
        task.setStatus(TaskStatus.IN_PROGRESS);
        if (task.getStartedAt() == null) {
            task.setStartedAt(LocalDateTime.now());
        }
        if (task.getProgress() == 0) {
            task.setProgress(1);
        }
        task = taskRepository.save(task);
        return TaskMapper.toDTO(task);
    }

    @Override
    @Transactional
    public TaskDTO completeTask(String taskId) {
        Task task = getTaskOrThrow(taskId);
        task.setStatus(TaskStatus.DONE);
        task.setProgress(100);
        if (task.getCompletedAt() == null) {
            task.setCompletedAt(LocalDateTime.now());
        }
        task = taskRepository.save(task);
        return TaskMapper.toDTO(task);
    }

    @Override
    @Transactional
    public TaskDTO cancelTask(String taskId) {
        Task task = getTaskOrThrow(taskId);
        task.setStatus(TaskStatus.CANCELLED);
        if (task.getCancelledAt() == null) {
            task.setCancelledAt(LocalDateTime.now());
        }
        task = taskRepository.save(task);
        return TaskMapper.toDTO(task);
    }

    @Override
    @Transactional
    public TaskDTO updateProgress(String taskId, Integer progress) {
        Task task = getTaskOrThrow(taskId);
        task.setProgress(progress);
        task = taskRepository.save(task);
        return TaskMapper.toDTO(task);
    }

    @Override
    @Transactional
    public TaskDTO addNote(String taskId, String note) {
        Task task = getTaskOrThrow(taskId);
        String existingNotes = task.getNotes();
        if (existingNotes != null && !existingNotes.isEmpty()) {
            task.setNotes(existingNotes + "\n" + note);
        } else {
            task.setNotes(note);
        }
        task = taskRepository.save(task);
        return TaskMapper.toDTO(task);
    }

    @Override
    @Transactional
    public TaskDTO updatePriority(String taskId, String priority) {
        Task task = getTaskOrThrow(taskId);
        task.setPriority(Priority.fromDisplayName(priority));
        task = taskRepository.save(task);
        return TaskMapper.toDTO(task);
    }

    @Override
    @Transactional
    public void reorderTasks(int year, int week, List<String> taskIds) {
        List<Task> tasks = taskRepository.findAllById(taskIds);
        for (int i = 0; i < taskIds.size(); i++) {
            String taskId = taskIds.get(i);
            Task task = tasks.stream()
                    .filter(t -> t.getId().equals(taskId))
                    .findFirst()
                    .orElseThrow();
            task.setDisplayOrder(i + 1);
        }
        taskRepository.saveAll(tasks);
    }

    @Override
    @Transactional
    public TaskDTO updateTask(String taskId, TaskDTO taskDTO) {
        Task task = getTaskOrThrow(taskId);
        if (taskDTO.getTitle() != null) task.setTitle(taskDTO.getTitle());
        if (taskDTO.getDescription() != null) task.setDescription(taskDTO.getDescription());
        if (taskDTO.getPriority() != null) task.setPriority(Priority.fromDisplayName(taskDTO.getPriority()));
        if (taskDTO.getProgress() != null) task.setProgress(taskDTO.getProgress());
        if (taskDTO.getTags() != null) task.setTagList(taskDTO.getTags());
        if (taskDTO.getNotes() != null) task.setNotes(taskDTO.getNotes());
        task = taskRepository.save(task);
        return TaskMapper.toDTO(task);
    }

    @Override
    @Transactional
    public void addGoal(int year, int week, String description) {
        List<WeeklyGoal> goals = weeklyGoalRepository.findByGoalYearAndGoalWeekOrderByGoalIndexAsc(year, week);
        int maxIndex = goals.stream()
                .mapToInt(WeeklyGoal::getGoalIndex)
                .max()
                .orElse(0);

        WeeklyGoal goal = WeeklyGoal.builder()
                .goalYear(year)
                .goalWeek(week)
                .goalIndex(maxIndex + 1)
                .description(description)
                .completed(false)
                .build();

        weeklyGoalRepository.save(goal);
        log.info("添加周目标: {} ({}-W{})", description, year, week);
    }

    @Override
    @Transactional
    public void completeGoal(int year, int week, int index) {
        WeeklyGoal goal = getGoalOrThrow(year, week, index);
        goal.setCompleted(true);
        weeklyGoalRepository.save(goal);
    }

    @Override
    @Transactional
    public void undoGoal(int year, int week, int index) {
        WeeklyGoal goal = getGoalOrThrow(year, week, index);
        goal.setCompleted(false);
        weeklyGoalRepository.save(goal);
    }

    @Override
    @Transactional
    public void deleteGoal(int year, int week, int index) {
        WeeklyGoal goal = getGoalOrThrow(year, week, index);
        weeklyGoalRepository.delete(goal);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getGoals(int year, int week) {
        return weeklyGoalRepository.findByGoalYearAndGoalWeekOrderByGoalIndexAsc(year, week)
                .stream()
                .map(g -> (g.getCompleted() ? "[x] " : "[ ] ") + g.getDescription())
                .collect(Collectors.toList());
    }

    private Task getTaskOrThrow(String taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("任务不存在: " + taskId));
    }

    private WeeklyGoal getGoalOrThrow(int year, int week, int index) {
        return weeklyGoalRepository.findByGoalYearAndGoalWeekOrderByGoalIndexAsc(year, week)
                .stream()
                .filter(g -> g.getGoalIndex() == index)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("周目标不存在"));
    }
}
