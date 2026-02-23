// [AI] 2026-02-22 kxshi: Markdown 解析器测试
package com.taskmanager.util;

import com.taskmanager.domain.Task;
import com.taskmanager.domain.WeeklyGoal;
import com.taskmanager.domain.enums.Priority;
import com.taskmanager.domain.enums.TaskStatus;
import com.taskmanager.domain.enums.TaskType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Markdown 解析器测试
 */
class MarkdownParserTest {

    @Test
    void testParseTasksBasic() {
        String markdown = """
                # 每日任务 - 2026-02-22 (周六)

                ## 紧急重要

                - [x] **完成测试代码** [分类:紧急重要] [进度:100%]
                  - ID: `abc12345`
                  - 状态: 已完成
                  - 标签: `测试` `开发`
                  - 描述: 编写单元测试
                  - 创建时间: 2026-02-22 09:00:00
                  - 完成时间: 2026-02-22 18:00:00

                ## 不紧急不重要

                - [ ] **学习新技术** [优先级:低] [进度:0%]
                  - ID: `def67890`
                  - 状态: 待办
                """;

        LocalDate date = LocalDate.of(2026, 2, 22);
        List<Task> tasks = MarkdownParser.parseTasks(markdown, TaskType.DAILY, date, null, null);

        assertNotNull(tasks);
        assertEquals(2, tasks.size());

        // 验证第一个任务
        Task task1 = tasks.get(0);
        assertEquals("abc12345", task1.getId());
        assertEquals("完成测试代码", task1.getTitle());
        assertEquals(Priority.URGENT_IMPORTANT, task1.getPriority());
        assertEquals(TaskStatus.DONE, task1.getStatus());
        assertEquals(100, task1.getProgress());
        assertEquals(TaskType.DAILY, task1.getTaskType());
        assertEquals(date, task1.getTaskDate());

        List<String> tags = task1.getTagList();
        assertNotNull(tags);
        assertEquals(2, tags.size());
        assertTrue(tags.contains("测试"));
        assertTrue(tags.contains("开发"));

        assertEquals("编写单元测试", task1.getDescription());
        assertNotNull(task1.getCreatedAt());
        assertNotNull(task1.getCompletedAt());

        // 验证第二个任务（兼容旧格式）
        Task task2 = tasks.get(1);
        assertEquals("def67890", task2.getId());
        assertEquals("学习新技术", task2.getTitle());
        assertEquals(Priority.NOT_URGENT_NOT_IMPORTANT, task2.getPriority()); // "低" -> NOT_URGENT_NOT_IMPORTANT
        assertEquals(TaskStatus.TODO, task2.getStatus());
        assertEquals(0, task2.getProgress());
    }

    @Test
    void testParseTasksWithAllStatuses() {
        String markdown = """
                - [ ] **待办任务** [分类:紧急重要] [进度:0%]
                  - ID: `task001`

                - [~] **进行中任务** [分类:紧急重要] [进度:50%]
                  - ID: `task002`

                - [x] **已完成任务** [分类:紧急重要] [进度:100%]
                  - ID: `task003`

                - [-] **已取消任务** [分类:紧急重要] [进度:30%]
                  - ID: `task004`
                """;

        List<Task> tasks = MarkdownParser.parseTasks(
                markdown,
                TaskType.DAILY,
                LocalDate.now(),
                null,
                null
        );

        assertEquals(4, tasks.size());
        assertEquals(TaskStatus.TODO, tasks.get(0).getStatus());
        assertEquals(TaskStatus.IN_PROGRESS, tasks.get(1).getStatus());
        assertEquals(TaskStatus.DONE, tasks.get(2).getStatus());
        assertEquals(TaskStatus.CANCELLED, tasks.get(3).getStatus());
    }

    @Test
    void testParseGoals() {
        String markdown = """
                # 每周任务 - 2026年第8周

                ## 本周目标

                1. [x] 完成 Spring Boot 迁移
                2. [ ] 编写测试代码
                3. [x] 部署到生产环境

                ## 任务列表
                """;

        List<WeeklyGoal> goals = MarkdownParser.parseGoals(markdown, 2026, 8);

        assertNotNull(goals);
        assertEquals(3, goals.size());

        WeeklyGoal goal1 = goals.get(0);
        assertEquals(2026, goal1.getGoalYear());
        assertEquals(8, goal1.getGoalWeek());
        assertEquals(1, goal1.getGoalIndex());
        assertEquals("完成 Spring Boot 迁移", goal1.getDescription());
        assertTrue(goal1.getCompleted());

        WeeklyGoal goal2 = goals.get(1);
        assertEquals(2, goal2.getGoalIndex());
        assertEquals("编写测试代码", goal2.getDescription());
        assertFalse(goal2.getCompleted());

        WeeklyGoal goal3 = goals.get(2);
        assertEquals(3, goal3.getGoalIndex());
        assertTrue(goal3.getCompleted());
    }

    @Test
    void testExtractDateFromFilename() {
        LocalDate date = MarkdownParser.extractDateFromFilename("2026-02-22.md");
        assertEquals(LocalDate.of(2026, 2, 22), date);
    }

    @Test
    void testExtractWeekFromFilename() {
        int[] week = MarkdownParser.extractWeekFromFilename("2026-W08.md");
        assertNotNull(week);
        assertEquals(2, week.length);
        assertEquals(2026, week[0]);
        assertEquals(8, week[1]);
    }

    @Test
    void testParseTasksWithNotes() {
        String markdown = """
                - [~] **任务标题** [分类:紧急重要] [进度:50%]
                  - ID: `test123`
                  - 状态: 进行中
                  - 备注: 这是一个重要的备注信息
                """;

        List<Task> tasks = MarkdownParser.parseTasks(
                markdown,
                TaskType.DAILY,
                LocalDate.now(),
                null,
                null
        );

        assertEquals(1, tasks.size());
        Task task = tasks.get(0);
        assertEquals("这是一个重要的备注信息", task.getNotes());
    }

    @Test
    void testParseEmptyMarkdown() {
        String markdown = """
                # 每日任务 - 2026-02-22

                ## 紧急重要

                *暂无任务*
                """;

        List<Task> tasks = MarkdownParser.parseTasks(
                markdown,
                TaskType.DAILY,
                LocalDate.now(),
                null,
                null
        );

        assertNotNull(tasks);
        assertTrue(tasks.isEmpty());
    }
}
