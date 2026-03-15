// [AI] 2026-02-22 kxshi: 任务实体类
package com.taskmanager.domain;

import com.taskmanager.domain.enums.Priority;
import com.taskmanager.domain.enums.TaskStatus;
import com.taskmanager.domain.enums.TaskType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.GenericGenerator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 任务实体
 *
 * 核心字段：
 * - id: UUID 前8位十六进制
 * - title: 任务标题
 * - priority: 四象限优先级
 * - status: 任务状态
 * - progress: 进度 (0-100)
 * - taskType: 任务类型 (DAILY/WEEKLY)
 * - taskDate: 日任务日期
 * - taskYear/taskWeek: 周任务年份和周数
 */
@Entity
@Table(name = "tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(com.taskmanager.listener.TaskEntityListener.class)
public class Task {

    /**
     * UUID 前8位十六进制 ID
     */
    @Id
    @GeneratedValue(generator = "uuid8")
    @GenericGenerator(name = "uuid8", strategy = "com.taskmanager.util.UUID8Generator")
    @Column(length = 8)
    private String id;

    /**
     * 任务标题
     */
    @Column(nullable = false, length = 500)
    private String title;

    /**
     * 任务描述
     */
    @Column(length = 2000)
    private String description;

    /**
     * 四象限优先级
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    /**
     * 任务状态
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status;

    /**
     * 任务进度 (0-100)
     */
    @Column(nullable = false)
    private Integer progress;

    /**
     * 任务类型
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskType taskType;

    /**
     * 日任务日期 (仅 DAILY 类型使用)
     */
    @Column(name = "task_date")
    private LocalDate taskDate;

    /**
     * 周任务年份 (仅 WEEKLY 类型使用)
     */
    @Column(name = "task_year")
    private Integer taskYear;

    /**
     * 周任务周数 (仅 WEEKLY 类型使用)
     */
    @Column(name = "task_week")
    private Integer taskWeek;

    /**
     * 标签列表 (逗号分隔)
     */
    @Column(length = 500)
    private String tags;

    /**
     * 备注
     */
    @Column(length = 2000)
    private String notes;

    /**
     * 显示顺序
     */
    @Column(name = "display_order")
    private Integer displayOrder;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * 开始时间
     */
    @Column(name = "started_at")
    private LocalDateTime startedAt;

    /**
     * 完成时间
     */
    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    /**
     * 取消时间
     */
    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    /**
     * 最后更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * 持久化前设置创建时间
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (progress == null) {
            progress = 0;
        }
        if (status == null) {
            status = TaskStatus.TODO;
        }
    }

    /**
     * 更新前设置更新时间
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * 获取标签列表
     */
    public List<String> getTagList() {
        if (tags == null || tags.isEmpty()) {
            return new ArrayList<>();
        }
        return List.of(tags.split(","));
    }

    /**
     * 设置标签列表
     */
    public void setTagList(List<String> tagList) {
        if (tagList == null || tagList.isEmpty()) {
            this.tags = null;
        } else {
            this.tags = String.join(",", tagList);
        }
    }
}
