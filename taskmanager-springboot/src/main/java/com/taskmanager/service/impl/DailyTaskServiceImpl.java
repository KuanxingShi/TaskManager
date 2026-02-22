// [AI] 2026-02-22 kxshi: 日任务服务实现
package com.taskmanager.service.impl;

import com.taskmanager.domain.Task;
import com.taskmanager.domain.enums.Priority;
import com.taskmanager.domain.enums.TaskStatus;
import com.taskmanager.domain.enums.TaskType;
import com.taskmanager.dto.TaskDTO;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.service.DailyTaskService;
import com.taskmanager.util.TaskMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 日任务服务实现
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DailyTaskServiceImpl implements DailyTaskService {

    private final TaskRepository taskRepository;

    @Value("${taskmanager.carryover.daily-lookback-days:30}")
    private int dailyLookbackDays;

    @Override
    @Transactional(readOnly = true)
    public List<TaskDTO> getDailyTasks(LocalDate date) {
        // 1. 获取当前日期的任务
        List<Task> currentTasks = taskRepository.findByTaskTypeAndTaskDateOrderByDisplayOrderAsc(
                TaskType.DAILY, date);

        // 2. 获取遗留任务（未完成的历史任务）
        LocalDate lookbackDate = date.minusDays(dailyLookbackDays);
        List<Task> incompleteTasks = taskRepository.findIncompleteDailyTasks(lookbackDate, date);

        // 3. 获取延迟完成的任务（完成时间晚于目标日期）
        List<Task> delayedTasks = taskRepository.findDelayedCompletedDailyTasks(lookbackDate, date);

        // 4. 合并任务列表
        List<TaskDTO> result = new ArrayList<>();

        // 添加当前任务
        currentTasks.forEach(task -> {
            TaskDTO dto = TaskMapper.toDTO(task);
            dto.setCarryover(false);
            result.add(dto);
        });

        // 添加遗留任务
        incompleteTasks.forEach(task -> {
            TaskDTO dto = TaskMapper.toDTO(task);
            dto.setCarryover(true);
            result.add(dto);
        });

        // 添加延迟完成的任务（需要还原状态）
        delayedTasks.forEach(task -> {
            TaskDTO dto = TaskMapper.toDTO(task);
            dto.setStatus("IN_PROGRESS");  // 还原为进行中
            dto.setCarryover(true);
            result.add(dto);
        });

        return result;
    }

    @Override
    @Transactional
    public TaskDTO addTask(LocalDate date, String title, String priority,
                           List<String> tags, String description) {
        // 获取当前最大显示顺序
        List<Task> existingTasks = taskRepository.findByTaskTypeAndTaskDateOrderByDisplayOrderAsc(
                TaskType.DAILY, date);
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
                .taskType(TaskType.DAILY)
                .taskDate(date)
                .displayOrder(maxOrder + 1)
                .build();

        if (tags != null && !tags.isEmpty()) {
            task.setTagList(tags);
        }

        task = taskRepository.save(task);
        log.info("添加日任务: {} ({})", task.getTitle(), task.getId());

        return TaskMapper.toDTO(task);
    }

    @Override
    @Transactional
    public void deleteTask(String taskId) {
        if (!taskRepository.existsById(taskId)) {
            throw new IllegalArgumentException("任务不存在: " + taskId);
        }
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
            task.setProgress(1);  // 开始后至少 1%
        }
        task = taskRepository.save(task);
        log.info("开始任务: {} ({})", task.getTitle(), task.getId());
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
        log.info("完成任务: {} ({})", task.getTitle(), task.getId());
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
        log.info("取消任务: {} ({})", task.getTitle(), task.getId());
        return TaskMapper.toDTO(task);
    }

    @Override
    @Transactional
    public TaskDTO updateProgress(String taskId, Integer progress) {
        if (progress < 0 || progress > 100) {
            throw new IllegalArgumentException("进度必须在 0-100 之间");
        }

        Task task = getTaskOrThrow(taskId);
        task.setProgress(progress);
        // 状态转换由 TaskEntityListener 自动处理
        task = taskRepository.save(task);
        log.info("更新任务进度: {} -> {}%", task.getTitle(), progress);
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
        log.info("添加备注: {} ({})", task.getTitle(), task.getId());
        return TaskMapper.toDTO(task);
    }

    @Override
    @Transactional
    public TaskDTO updatePriority(String taskId, String priority) {
        Task task = getTaskOrThrow(taskId);
        task.setPriority(Priority.fromDisplayName(priority));
        task = taskRepository.save(task);
        log.info("更新任务优先级: {} -> {}", task.getTitle(), priority);
        return TaskMapper.toDTO(task);
    }

    @Override
    @Transactional
    public void reorderTasks(LocalDate date, List<String> taskIds) {
        List<Task> tasks = taskRepository.findAllById(taskIds);
        if (tasks.size() != taskIds.size()) {
            throw new IllegalArgumentException("部分任务 ID 无效");
        }

        // 按新顺序更新 displayOrder
        for (int i = 0; i < taskIds.size(); i++) {
            String taskId = taskIds.get(i);
            Task task = tasks.stream()
                    .filter(t -> t.getId().equals(taskId))
                    .findFirst()
                    .orElseThrow();
            task.setDisplayOrder(i + 1);
        }

        taskRepository.saveAll(tasks);
        log.info("重新排序任务: {} 个任务", taskIds.size());
    }

    @Override
    @Transactional
    public TaskDTO updateTask(String taskId, TaskDTO taskDTO) {
        Task task = getTaskOrThrow(taskId);

        // 更新字段
        if (taskDTO.getTitle() != null) {
            task.setTitle(taskDTO.getTitle());
        }
        if (taskDTO.getDescription() != null) {
            task.setDescription(taskDTO.getDescription());
        }
        if (taskDTO.getPriority() != null) {
            task.setPriority(Priority.fromDisplayName(taskDTO.getPriority()));
        }
        if (taskDTO.getProgress() != null) {
            task.setProgress(taskDTO.getProgress());
        }
        if (taskDTO.getTags() != null) {
            task.setTagList(taskDTO.getTags());
        }
        if (taskDTO.getNotes() != null) {
            task.setNotes(taskDTO.getNotes());
        }

        task = taskRepository.save(task);
        log.info("更新任务: {} ({})", task.getTitle(), task.getId());
        return TaskMapper.toDTO(task);
    }

    private Task getTaskOrThrow(String taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("任务不存在: " + taskId));
    }
}
