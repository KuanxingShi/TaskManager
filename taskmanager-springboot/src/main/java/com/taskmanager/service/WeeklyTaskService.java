// [AI] 2026-02-22 kxshi: 周任务服务接口
package com.taskmanager.service;

import com.taskmanager.dto.TaskDTO;

import java.util.List;

/**
 * 周任务服务接口
 */
public interface WeeklyTaskService {

    /**
     * 获取指定年份和周数的所有任务（含遗留任务）
     */
    List<TaskDTO> getWeeklyTasks(int year, int week);

    /**
     * 添加周任务
     */
    TaskDTO addTask(int year, int week, String title, String priority, List<String> tags, String description);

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
    void reorderTasks(int year, int week, List<String> taskIds);

    /**
     * 更新任务
     */
    TaskDTO updateTask(String taskId, TaskDTO taskDTO);

    /**
     * 添加周目标
     */
    void addGoal(int year, int week, String description);

    /**
     * 完成周目标
     */
    void completeGoal(int year, int week, int index);

    /**
     * 撤销完成周目标
     */
    void undoGoal(int year, int week, int index);

    /**
     * 删除周目标
     */
    void deleteGoal(int year, int week, int index);

    /**
     * 获取周目标列表
     */
    List<String> getGoals(int year, int week);
}
