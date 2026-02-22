// [AI] 2026-02-22 kxshi: 任务实体监听器 - 自动状态转换
package com.taskmanager.listener;

import com.taskmanager.domain.Task;
import com.taskmanager.domain.enums.TaskStatus;
import jakarta.persistence.PreUpdate;

import java.time.LocalDateTime;

/**
 * 任务实体监听器
 *
 * 核心功能：
 * 1. 进度 > 0 且状态为 TODO → 自动转为 IN_PROGRESS
 * 2. 进度 = 100 → 自动转为 DONE
 */
public class TaskEntityListener {

    /**
     * 更新前自动状态转换
     */
    @PreUpdate
    public void onUpdate(Task task) {
        // 规则1: 进度 > 0 且状态为 TODO → 自动开始任务
        if (task.getProgress() > 0 && task.getStatus() == TaskStatus.TODO) {
            task.setStatus(TaskStatus.IN_PROGRESS);
            if (task.getStartedAt() == null) {
                task.setStartedAt(LocalDateTime.now());
            }
        }

        // 规则2: 进度 = 100 → 自动完成任务
        if (task.getProgress() == 100 && task.getStatus() != TaskStatus.DONE) {
            task.setStatus(TaskStatus.DONE);
            if (task.getCompletedAt() == null) {
                task.setCompletedAt(LocalDateTime.now());
            }
        }

        // 规则3: 状态为 CANCELLED → 记录取消时间
        if (task.getStatus() == TaskStatus.CANCELLED && task.getCancelledAt() == null) {
            task.setCancelledAt(LocalDateTime.now());
        }
    }
}
