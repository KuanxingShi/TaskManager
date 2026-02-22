// [AI] 2026-02-22 kxshi: Markdown 生成器 - 生成与 Python 版本兼容的格式
package com.taskmanager.util;

import com.taskmanager.domain.Task;
import com.taskmanager.domain.WeeklyGoal;
import com.taskmanager.domain.enums.Priority;
import com.taskmanager.domain.enums.TaskStatus;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Markdown 生成器
 *
 * 生成与 Python 版本兼容的 Markdown 格式
 */
public class MarkdownGenerator {

    private static final DateTimeFormatter DATETIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("MM/dd");

    private static final String[] WEEKDAY_NAMES = {
            "周一", "周二", "周三", "周四", "周五", "周六", "周日"
    };

    /**
     * 生成日任务 Markdown 文件
     */
    public static String generateDailyMarkdown(LocalDate date, List<Task> tasks) {
        StringBuilder sb = new StringBuilder();

        // 标题
        String weekday = getWeekdayName(date);
        sb.append("# 每日任务 - ").append(date).append(" (").append(weekday).append(")\n\n");

        // 按四象限分组
        Map<Priority, List<Task>> sections = new EnumMap<>(Priority.class);
        for (Priority priority : Priority.values()) {
            sections.put(priority, new ArrayList<>());
        }

        for (Task task : tasks) {
            sections.get(task.getPriority()).add(task);
        }

        // 输出各象限任务
        for (Priority priority : Priority.values()) {
            sb.append("## ").append(priority.getDisplayName()).append("\n\n");

            List<Task> sectionTasks = sections.get(priority);
            if (sectionTasks.isEmpty()) {
                sb.append("*暂无任务*\n\n");
            } else {
                for (Task task : sectionTasks) {
                    sb.append(taskToMarkdown(task)).append("\n\n");
                }
            }
        }

        // 统计表格
        sb.append(buildStatsTable(tasks, null));

        return sb.toString();
    }

    /**
     * 生成周任务 Markdown 文件
     */
    public static String generateWeeklyMarkdown(int year, int week, List<Task> tasks, List<WeeklyGoal> goals) {
        StringBuilder sb = new StringBuilder();

        // 标题
        LocalDate[] weekRange = DateUtils.getWeekRange(year, week);
        LocalDate start = weekRange[0];
        LocalDate end = weekRange[1];

        sb.append("# 每周任务 - ").append(year).append("年第").append(week).append("周 (")
                .append(start.format(DATE_FORMATTER)).append(" ~ ")
                .append(end.format(DATE_FORMATTER)).append(")\n\n");

        // 本周目标
        sb.append("## 本周目标\n\n");
        if (goals == null || goals.isEmpty()) {
            sb.append("*暂无目标*\n");
        } else {
            for (WeeklyGoal goal : goals) {
                String marker = goal.getCompleted() ? "x" : " ";
                sb.append(goal.getGoalIndex()).append(". [").append(marker).append("] ")
                        .append(goal.getDescription()).append("\n");
            }
        }
        sb.append("\n");

        // 任务列表
        sb.append("## 任务列表\n\n");

        // 按四象限分组
        Map<Priority, List<Task>> sections = new EnumMap<>(Priority.class);
        for (Priority priority : Priority.values()) {
            sections.put(priority, new ArrayList<>());
        }

        for (Task task : tasks) {
            sections.get(task.getPriority()).add(task);
        }

        // 输出各象限任务
        for (Priority priority : Priority.values()) {
            sb.append("### ").append(priority.getDisplayName()).append("\n\n");

            List<Task> sectionTasks = sections.get(priority);
            if (sectionTasks.isEmpty()) {
                sb.append("*暂无任务*\n\n");
            } else {
                for (Task task : sectionTasks) {
                    sb.append(taskToMarkdown(task)).append("\n\n");
                }
            }
        }

        // 统计表格（含目标完成率）
        List<String[]> extraRows = new ArrayList<>();
        if (goals != null && !goals.isEmpty()) {
            long completedGoals = goals.stream().filter(WeeklyGoal::getCompleted).count();
            int totalGoals = goals.size();
            double goalRate = (completedGoals * 100.0) / totalGoals;
            extraRows.add(new String[]{
                    "目标完成率",
                    String.format("%.1f%% (%d/%d)", goalRate, completedGoals, totalGoals)
            });
        }

        sb.append(buildStatsTable(tasks, extraRows.isEmpty() ? null : extraRows));

        return sb.toString();
    }

    /**
     * 将单个任务转换为 Markdown 格式
     */
    private static String taskToMarkdown(Task task) {
        StringBuilder sb = new StringBuilder();

        // 标题行
        String marker = task.getStatus().getMarkdownSymbol();
        sb.append("- [").append(marker).append("] **").append(task.getTitle())
                .append("** [分类:").append(task.getPriority().getDisplayName())
                .append("] [进度:").append(task.getProgress()).append("%]\n");

        // 元数据
        sb.append("  - ID: `").append(task.getId()).append("`\n");
        sb.append("  - 状态: ").append(getStatusDisplayName(task.getStatus())).append("\n");

        // 标签
        List<String> tags = task.getTagList();
        if (tags != null && !tags.isEmpty()) {
            String tagsStr = tags.stream()
                    .map(t -> "`" + t + "`")
                    .collect(Collectors.joining(" "));
            sb.append("  - 标签: ").append(tagsStr).append("\n");
        }

        // 描述
        if (task.getDescription() != null && !task.getDescription().isEmpty()) {
            sb.append("  - 描述: ").append(task.getDescription()).append("\n");
        }

        // 时间戳
        if (task.getCreatedAt() != null) {
            sb.append("  - 创建时间: ").append(task.getCreatedAt().format(DATETIME_FORMATTER)).append("\n");
        }
        if (task.getStartedAt() != null) {
            sb.append("  - 开始时间: ").append(task.getStartedAt().format(DATETIME_FORMATTER)).append("\n");
        }
        if (task.getCompletedAt() != null) {
            sb.append("  - 完成时间: ").append(task.getCompletedAt().format(DATETIME_FORMATTER)).append("\n");
        }

        // 备注
        if (task.getNotes() != null && !task.getNotes().isEmpty()) {
            sb.append("  - 备注: ").append(task.getNotes()).append("\n");
        }

        return sb.toString();
    }

    /**
     * 构建统计表格
     */
    private static String buildStatsTable(List<Task> tasks, List<String[]> extraRows) {
        StringBuilder sb = new StringBuilder();

        int total = tasks.size();
        long done = tasks.stream().filter(t -> t.getStatus() == TaskStatus.DONE).count();
        long inProgress = tasks.stream().filter(t -> t.getStatus() == TaskStatus.IN_PROGRESS).count();
        long todo = tasks.stream().filter(t -> t.getStatus() == TaskStatus.TODO).count();
        long cancelled = tasks.stream().filter(t -> t.getStatus() == TaskStatus.CANCELLED).count();
        double rate = total > 0 ? (done * 100.0) / total : 0;

        sb.append("---\n\n");
        sb.append("## 统计\n\n");
        sb.append("| 指标 | 数值 |\n");
        sb.append("|------|------|\n");
        sb.append("| 总任务数 | ").append(total).append(" |\n");
        sb.append("| 已完成 | ").append(done).append(" |\n");
        sb.append("| 进行中 | ").append(inProgress).append(" |\n");
        sb.append("| 待办 | ").append(todo).append(" |\n");
        sb.append("| 已取消 | ").append(cancelled).append(" |\n");
        sb.append("| 完成率 | ").append(String.format("%.1f%%", rate)).append(" |\n");

        // 额外行
        if (extraRows != null) {
            for (String[] row : extraRows) {
                sb.append("| ").append(row[0]).append(" | ").append(row[1]).append(" |\n");
            }
        }

        sb.append("\n");
        return sb.toString();
    }

    /**
     * 获取星期名称
     */
    private static String getWeekdayName(LocalDate date) {
        return WEEKDAY_NAMES[date.getDayOfWeek().getValue() - 1];
    }

    /**
     * 获取状态中文名称
     */
    private static String getStatusDisplayName(TaskStatus status) {
        switch (status) {
            case TODO:
                return "待办";
            case IN_PROGRESS:
                return "进行中";
            case DONE:
                return "已完成";
            case CANCELLED:
                return "已取消";
            default:
                return status.name();
        }
    }
}
