// [AI] 2026-02-22 kxshi: 任务实体-DTO 映射工具
package com.taskmanager.util;

import com.taskmanager.domain.Task;
import com.taskmanager.dto.TaskDTO;

/**
 * 任务实体和 DTO 之间的映射工具
 */
public class TaskMapper {

    /**
     * 实体转 DTO
     */
    public static TaskDTO toDTO(Task task) {
        if (task == null) {
            return null;
        }

        return TaskDTO.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .priority(task.getPriority().getDisplayName())
                .status(task.getStatus().name())
                .progress(task.getProgress())
                .taskType(task.getTaskType().name())
                .taskDate(task.getTaskDate())
                .taskYear(task.getTaskYear())
                .taskWeek(task.getTaskWeek())
                .tags(task.getTagList())
                .notes(task.getNotes())
                .displayOrder(task.getDisplayOrder())
                .createdAt(task.getCreatedAt())
                .startedAt(task.getStartedAt())
                .completedAt(task.getCompletedAt())
                .cancelledAt(task.getCancelledAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}
