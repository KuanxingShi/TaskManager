// [AI] 2026-02-22 kxshi: 日任务服务接口
package com.taskmanager.service;

import com.taskmanager.dto.TaskDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * 日任务服务接口
 */
public interface DailyTaskService {

    /**
     * 获取指定日期的所有任务（含遗留任务）
     */
    List<TaskDTO> getDailyTasks(LocalDate date);

    /**
     * 添加日任务
     */
    TaskDTO addTask(LocalDate date, String title, String priority, List<String> tags, String description);

    /**
     * 删除任务
     */
    void deleteTask(String taskId);

    /**
     * 开始任务
     */
    TaskDTO startTask(String taskId);

    /**
     * 完成任务
     */
    TaskDTO completeTask(String taskId);

    /**
     * 取消任务
     */
    TaskDTO cancelTask(String taskId);

    /**
     * 更新任务进度
     */
    TaskDTO updateProgress(String taskId, Integer progress);

    /**
     * 添加备注
     */
    TaskDTO addNote(String taskId, String note);

    /**
     * 修改优先级
     */
    TaskDTO updatePriority(String taskId, String priority);

    /**
     * 重新排序任务
     */
    void reorderTasks(LocalDate date, List<String> taskIds);

    /**
     * 更新任务
     */
    TaskDTO updateTask(String taskId, TaskDTO taskDTO);
}
