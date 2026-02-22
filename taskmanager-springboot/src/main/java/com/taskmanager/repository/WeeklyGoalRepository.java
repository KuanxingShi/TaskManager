// [AI] 2026-02-22 kxshi: 周目标数据访问接口
package com.taskmanager.repository;

import com.taskmanager.domain.WeeklyGoal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 周目标数据访问接口
 */
@Repository
public interface WeeklyGoalRepository extends JpaRepository<WeeklyGoal, Long> {

    /**
     * 查询指定年份和周数的所有目标（按索引排序）
     */
    List<WeeklyGoal> findByGoalYearAndGoalWeekOrderByGoalIndexAsc(Integer year, Integer week);

    /**
     * 删除指定年份和周数的所有目标
     */
    void deleteByGoalYearAndGoalWeek(Integer year, Integer week);
}
