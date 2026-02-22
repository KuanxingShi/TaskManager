// [AI] 2026-02-22 kxshi: Markdown 解析器 - 兼容 Python 版本格式
package com.taskmanager.util;

import com.taskmanager.domain.Task;
import com.taskmanager.domain.WeeklyGoal;
import com.taskmanager.domain.enums.Priority;
import com.taskmanager.domain.enums.TaskStatus;
import com.taskmanager.domain.enums.TaskType;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Markdown 解析器
 *
 * 解析 Python 版本生成的 Markdown 文件格式：
 * - [x] **任务标题** [分类:紧急重要] [进度:100%]
 *   - ID: `abc12345`
 *   - 状态: 已完成
 *   - 标签: `tag1` `tag2`
 */
@Slf4j
public class MarkdownParser {

    // 任务标题行正则：兼容 [分类:XXX] 和 [优先级:XXX]
    private static final Pattern TASK_PATTERN = Pattern.compile(
            "^-\\s*\\[([x~\\- ])\\]\\s*\\*\\*(.+?)\\*\\*\\s*\\[(?:分类|优先级):(.+?)\\]\\s*\\[进度:(\\d+)%\\]"
    );

    // 元数据行正则：  - Key: Value
    private static final Pattern META_PATTERN = Pattern.compile(
            "^\\s*-\\s*(.+?):\\s*(.+)$"
    );

    // 周目标正则：1. [x] 目标描述
    private static final Pattern GOAL_PATTERN = Pattern.compile(
            "^(\\d+)\\.\\s*\\[([x ])\\]\\s*(.+)$"
    );

    private static final DateTimeFormatter DATETIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 从 Markdown 文件内容解析任务列表
     */
    public static List<Task> parseTasks(String content, TaskType taskType,
                                        LocalDate taskDate, Integer taskYear, Integer taskWeek) {
        List<Task> tasks = new ArrayList<>();
        String[] lines = content.split("\n");

        List<String> currentTaskLines = new ArrayList<>();

        for (String line : lines) {
            Matcher taskMatcher = TASK_PATTERN.matcher(line);

            if (taskMatcher.matches()) {
                // 遇到新任务，先处理之前的任务
                if (!currentTaskLines.isEmpty()) {
                    Task task = parseSingleTask(currentTaskLines, taskType, taskDate, taskYear, taskWeek);
                    if (task != null) {
                        tasks.add(task);
                    }
                }
                currentTaskLines.clear();
                currentTaskLines.add(line);
            } else if (!currentTaskLines.isEmpty() && META_PATTERN.matcher(line).matches()) {
                // 元数据行
                currentTaskLines.add(line);
            } else if (!currentTaskLines.isEmpty() && !line.trim().isEmpty() && !line.startsWith("#")) {
                // 遇到非任务行，处理当前任务
                Task task = parseSingleTask(currentTaskLines, taskType, taskDate, taskYear, taskWeek);
                if (task != null) {
                    tasks.add(task);
                }
                currentTaskLines.clear();
            }
        }

        // 处理最后一个任务
        if (!currentTaskLines.isEmpty()) {
            Task task = parseSingleTask(currentTaskLines, taskType, taskDate, taskYear, taskWeek);
            if (task != null) {
                tasks.add(task);
            }
        }

        log.info("解析 Markdown 文件: 找到 {} 个任务", tasks.size());
        return tasks;
    }

    /**
     * 解析单个任务
     */
    private static Task parseSingleTask(List<String> lines, TaskType taskType,
                                        LocalDate taskDate, Integer taskYear, Integer taskWeek) {
        if (lines.isEmpty()) {
            return null;
        }

        Matcher matcher = TASK_PATTERN.matcher(lines.get(0));
        if (!matcher.matches()) {
            return null;
        }

        // 解析标题行
        String statusMarker = matcher.group(1);
        String title = matcher.group(2);
        String priorityStr = matcher.group(3);
        int progress = Integer.parseInt(matcher.group(4));

        Task task = Task.builder()
                .title(title)
                .status(parseStatus(statusMarker))
                .priority(Priority.fromDisplayName(priorityStr))
                .progress(progress)
                .taskType(taskType)
                .taskDate(taskDate)
                .taskYear(taskYear)
                .taskWeek(taskWeek)
                .build();

        // 解析元数据
        for (int i = 1; i < lines.size(); i++) {
            Matcher metaMatcher = META_PATTERN.matcher(lines.get(i));
            if (!metaMatcher.matches()) {
                continue;
            }

            String key = metaMatcher.group(1).trim();
            String value = metaMatcher.group(2).trim();

            switch (key) {
                case "ID":
                    task.setId(value.replaceAll("`", ""));
                    break;
                case "标签":
                    List<String> tags = new ArrayList<>();
                    for (String tag : value.split("\\s+")) {
                        String cleanTag = tag.replaceAll("`", "").trim();
                        if (!cleanTag.isEmpty()) {
                            tags.add(cleanTag);
                        }
                    }
                    task.setTagList(tags);
                    break;
                case "描述":
                    task.setDescription(value);
                    break;
                case "创建时间":
                    task.setCreatedAt(parseDateTime(value));
                    break;
                case "开始时间":
                    task.setStartedAt(parseDateTime(value));
                    break;
                case "完成时间":
                    task.setCompletedAt(parseDateTime(value));
                    break;
                case "备注":
                    task.setNotes(value);
                    break;
            }
        }

        return task;
    }

    /**
     * 解析周目标列表
     */
    public static List<WeeklyGoal> parseGoals(String content, int year, int week) {
        List<WeeklyGoal> goals = new ArrayList<>();
        String[] lines = content.split("\n");

        boolean inGoalsSection = false;

        for (String line : lines) {
            // 检测本周目标章节
            if (line.trim().startsWith("## 本周目标")) {
                inGoalsSection = true;
                continue;
            }

            // 离开目标章节
            if (inGoalsSection && line.startsWith("##")) {
                break;
            }

            if (inGoalsSection) {
                Matcher matcher = GOAL_PATTERN.matcher(line);
                if (matcher.matches()) {
                    int index = Integer.parseInt(matcher.group(1));
                    String marker = matcher.group(2);
                    String description = matcher.group(3);

                    WeeklyGoal goal = WeeklyGoal.builder()
                            .goalYear(year)
                            .goalWeek(week)
                            .goalIndex(index)
                            .description(description)
                            .completed("x".equals(marker))
                            .build();

                    goals.add(goal);
                }
            }
        }

        log.info("解析周目标: 找到 {} 个目标", goals.size());
        return goals;
    }

    /**
     * 解析任务状态
     */
    private static TaskStatus parseStatus(String marker) {
        return TaskStatus.fromMarkdown(marker);
    }

    /**
     * 解析日期时间
     */
    private static LocalDateTime parseDateTime(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.isEmpty()) {
            return null;
        }

        try {
            return LocalDateTime.parse(dateTimeStr, DATETIME_FORMATTER);
        } catch (DateTimeParseException e) {
            log.warn("无法解析日期时间: {}", dateTimeStr);
            return null;
        }
    }

    /**
     * 从文件路径提取日期（YYYY-MM-DD.md）
     */
    public static LocalDate extractDateFromFilename(String filename) {
        String dateStr = filename.replace(".md", "");
        return LocalDate.parse(dateStr);
    }

    /**
     * 从文件路径提取年份和周数（YYYY-WNN.md）
     */
    public static int[] extractWeekFromFilename(String filename) {
        // YYYY-WNN.md
        String weekId = filename.replace(".md", "");
        String[] parts = weekId.split("-W");
        return new int[]{
                Integer.parseInt(parts[0]),
                Integer.parseInt(parts[1])
        };
    }
}
