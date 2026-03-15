// [AI] 2026-02-22 kxshi: 任务数据访问接口
package com.taskmanager.repository;

import com.taskmanager.domain.Task;
import com.taskmanager.domain.enums.TaskStatus;
import com.taskmanager.domain.enums.TaskType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * 任务数据访问接口
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, String> {

    /**
     * 查询指定日期的日任务（按显示顺序排序）
     */
    List<Task> findByTaskTypeAndTaskDateOrderByDisplayOrderAsc(TaskType taskType, LocalDate taskDate);

    /**
     * 查询指定年份和周数的周任务（按显示顺序排序）
     */
    List<Task> findByTaskTypeAndTaskYearAndTaskWeekOrderByDisplayOrderAsc(
            TaskType taskType, Integer year, Integer week);

    /**
     * 查询日期区间内的任务
     */
    @Query("SELECT t FROM Task t WHERE t.taskType = :taskType " +
           "AND t.taskDate BETWEEN :startDate AND :endDate " +
           "ORDER BY t.taskDate DESC, t.displayOrder ASC")
    List<Task> findTasksBetweenDates(
            @Param("taskType") TaskType taskType,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    /**
     * 查询未完成的日任务（用于遗留任务结转）
     * 回溯指定天数，排除已完成和已取消的任务
     */
    @Query("SELECT t FROM Task t WHERE t.taskType = 'DAILY' " +
           "AND t.taskDate >= :lookbackDate " +
           "AND t.taskDate < :targetDate " +
           "AND t.status NOT IN ('DONE', 'CANCELLED') " +
           "ORDER BY t.taskDate ASC, t.displayOrder ASC")
    List<Task> findIncompleteDailyTasks(
            @Param("lookbackDate") LocalDate lookbackDate,
            @Param("targetDate") LocalDate targetDate);

    /**
     * 查询未完成的周任务（用于遗留任务结转）
     * 回溯指定周数，排除已完成和已取消的任务
     */
    @Query("SELECT t FROM Task t WHERE t.taskType = 'WEEKLY' " +
           "AND (t.taskYear < :targetYear OR " +
           "     (t.taskYear = :targetYear AND t.taskWeek < :targetWeek)) " +
           "AND (t.taskYear > :lookbackYear OR " +
           "     (t.taskYear = :lookbackYear AND t.taskWeek >= :lookbackWeek)) " +
           "AND t.status NOT IN ('DONE', 'CANCELLED') " +
           "ORDER BY t.taskYear ASC, t.taskWeek ASC, t.displayOrder ASC")
    List<Task> findIncompleteWeeklyTasks(
            @Param("lookbackYear") Integer lookbackYear,
            @Param("lookbackWeek") Integer lookbackWeek,
            @Param("targetYear") Integer targetYear,
            @Param("targetWeek") Integer targetWeek);

    /**
     * 查询延迟完成的日任务（完成时间晚于目标日期）
     */
    @Query("SELECT t FROM Task t WHERE t.taskType = 'DAILY' " +
           "AND t.taskDate >= :lookbackDate " +
           "AND t.taskDate < :targetDate " +
           "AND t.status = 'DONE' " +
           "AND DATE(t.completedAt) > t.taskDate " +
           "ORDER BY t.taskDate ASC, t.displayOrder ASC")
    List<Task> findDelayedCompletedDailyTasks(
            @Param("lookbackDate") LocalDate lookbackDate,
            @Param("targetDate") LocalDate targetDate);

    /**
     * 删除指定日期的所有日任务
     */
    void deleteByTaskTypeAndTaskDate(TaskType taskType, LocalDate taskDate);

    /**
     * 删除指定年份和周数的所有周任务
     */
    void deleteByTaskTypeAndTaskYearAndTaskWeek(TaskType taskType, Integer year, Integer week);
}
