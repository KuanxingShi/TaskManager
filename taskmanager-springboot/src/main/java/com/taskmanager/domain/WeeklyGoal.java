// [AI] 2026-02-22 kxshi: 周目标实体类
package com.taskmanager.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

/**
 * 周目标实体
 *
 * 关联到特定的年份和周数
 */
@Entity
@Table(name = "weekly_goals",
       uniqueConstraints = @UniqueConstraint(columnNames = {"goal_year", "goal_week", "goal_index"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeeklyGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 目标年份
     */
    @Column(name = "goal_year", nullable = false)
    private Integer goalYear;

    /**
     * 目标周数
     */
    @Column(name = "goal_week", nullable = false)
    private Integer goalWeek;

    /**
     * 目标索引 (同一周内的排序)
     */
    @Column(name = "goal_index", nullable = false)
    private Integer goalIndex;

    /**
     * 目标描述
     */
    @Column(nullable = false, length = 1000)
    private String description;

    /**
     * 是否完成
     */
    @Column(nullable = false)
    private Boolean completed;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (completed == null) {
            completed = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
