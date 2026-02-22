// [AI] 2026-02-22 kxshi: 日任务 CLI 命令
package com.taskmanager.cli;

import com.taskmanager.domain.enums.Priority;
import com.taskmanager.dto.TaskDTO;
import com.taskmanager.service.DailyTaskService;
import com.taskmanager.util.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 日任务 CLI 命令组
 */
@Component
@RequiredArgsConstructor
@Command(
        name = "daily",
        description = "日任务管理命令",
        subcommands = {
                DailyCommand.ListCommand.class,
                DailyCommand.AddCommand.class,
                DailyCommand.StartCommand.class,
                DailyCommand.DoneCommand.class,
                DailyCommand.CancelCommand.class,
                DailyCommand.ProgressCommand.class,
                DailyCommand.DeleteCommand.class
        }
)
public class DailyCommand {

    /**
     * 列出日任务
     */
    @Component
    @RequiredArgsConstructor
    @Command(name = "list", description = "列出日任务")
    static class ListCommand implements Runnable {

        private final DailyTaskService dailyTaskService;

        @Option(names = {"-d", "--date"}, description = "日期 (YYYY-MM-DD)，默认今天")
        private String dateStr;

        @Override
        public void run() {
            LocalDate date = dateStr != null ? LocalDate.parse(dateStr) : DateUtils.today();

            List<TaskDTO> tasks = dailyTaskService.getDailyTasks(date);

            System.out.println("\n========================================");
            System.out.println("每日任务 - " + date + " (" + getWeekdayName(date) + ")");
            System.out.println("========================================\n");

            // 按四象限分组
            Map<String, List<TaskDTO>> sections = tasks.stream()
                    .collect(Collectors.groupingBy(TaskDTO::getPriority));

            for (Priority priority : Priority.values()) {
                String priorityName = priority.getDisplayName();
                List<TaskDTO> sectionTasks = sections.getOrDefault(priorityName, List.of());

                System.out.println("## " + priorityName);
                System.out.println();

                if (sectionTasks.isEmpty()) {
                    System.out.println("  *暂无任务*\n");
                } else {
                    for (TaskDTO task : sectionTasks) {
                        printTask(task);
                    }
                }
            }

            // 统计
            long total = tasks.size();
            long done = tasks.stream().filter(t -> "DONE".equals(t.getStatus())).count();
            long inProgress = tasks.stream().filter(t -> "IN_PROGRESS".equals(t.getStatus())).count();
            long todo = tasks.stream().filter(t -> "TODO".equals(t.getStatus())).count();

            System.out.println("========================================");
            System.out.println("统计");
            System.out.println("========================================");
            System.out.printf("总任务数: %d | 已完成: %d | 进行中: %d | 待办: %d\n",
                    total, done, inProgress, todo);
            if (total > 0) {
                System.out.printf("完成率: %.1f%%\n", (done * 100.0) / total);
            }
            System.out.println();
        }

        private void printTask(TaskDTO task) {
            String marker = getStatusMarker(task.getStatus());
            String carryoverMark = Boolean.TRUE.equals(task.getCarryover()) ? " [遗留]" : "";

            System.out.printf("  [%s] %s [%d%%]%s\n",
                    marker, task.getTitle(), task.getProgress(), carryoverMark);
            System.out.printf("      ID: %s | 状态: %s\n",
                    task.getId(), getStatusName(task.getStatus()));

            if (task.getTags() != null && !task.getTags().isEmpty()) {
                System.out.printf("      标签: %s\n", String.join(", ", task.getTags()));
            }
            System.out.println();
        }

        private String getStatusMarker(String status) {
            switch (status) {
                case "DONE": return "x";
                case "IN_PROGRESS": return "~";
                case "CANCELLED": return "-";
                default: return " ";
            }
        }

        private String getStatusName(String status) {
            switch (status) {
                case "DONE": return "已完成";
                case "IN_PROGRESS": return "进行中";
                case "CANCELLED": return "已取消";
                default: return "待办";
            }
        }

        private String getWeekdayName(LocalDate date) {
            String[] names = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"};
            return names[date.getDayOfWeek().getValue() - 1];
        }
    }

    /**
     * 添加日任务
     */
    @Component
    @RequiredArgsConstructor
    @Command(name = "add", description = "添加日任务")
    static class AddCommand implements Runnable {

        private final DailyTaskService dailyTaskService;

        @Parameters(index = "0", description = "任务标题")
        private String title;

        @Option(names = {"-d", "--date"}, description = "日期 (YYYY-MM-DD)，默认今天")
        private String dateStr;

        @Option(names = {"-p", "--priority"}, description = "优先级 (紧急重要/紧急不重要/不紧急重要/不紧急不重要)")
        private String priority = "不紧急不重要";

        @Option(names = {"-t", "--tags"}, description = "标签 (逗号分隔)", split = ",")
        private String[] tags;

        @Option(names = {"--desc"}, description = "任务描述")
        private String description;

        @Override
        public void run() {
            LocalDate date = dateStr != null ? LocalDate.parse(dateStr) : DateUtils.today();
            List<String> tagList = tags != null ? Arrays.asList(tags) : null;

            TaskDTO task = dailyTaskService.addTask(date, title, priority, tagList, description);

            System.out.println("✅ 任务添加成功！");
            System.out.printf("   ID: %s\n", task.getId());
            System.out.printf("   标题: %s\n", task.getTitle());
            System.out.printf("   优先级: %s\n", task.getPriority());
            System.out.printf("   日期: %s\n", date);
            System.out.println();
        }
    }

    /**
     * 开始任务
     */
    @Component
    @RequiredArgsConstructor
    @Command(name = "start", description = "开始任务")
    static class StartCommand implements Runnable {

        private final DailyTaskService dailyTaskService;

        @Parameters(index = "0", description = "任务 ID")
        private String taskId;

        @Override
        public void run() {
            TaskDTO task = dailyTaskService.startTask(taskId);
            System.out.printf("✅ 任务已开始: %s\n", task.getTitle());
        }
    }

    /**
     * 完成任务
     */
    @Component
    @RequiredArgsConstructor
    @Command(name = "done", description = "完成任务")
    static class DoneCommand implements Runnable {

        private final DailyTaskService dailyTaskService;

        @Parameters(index = "0", description = "任务 ID")
        private String taskId;

        @Override
        public void run() {
            TaskDTO task = dailyTaskService.completeTask(taskId);
            System.out.printf("✅ 任务已完成: %s\n", task.getTitle());
        }
    }

    /**
     * 取消任务
     */
    @Component
    @RequiredArgsConstructor
    @Command(name = "cancel", description = "取消任务")
    static class CancelCommand implements Runnable {

        private final DailyTaskService dailyTaskService;

        @Parameters(index = "0", description = "任务 ID")
        private String taskId;

        @Override
        public void run() {
            TaskDTO task = dailyTaskService.cancelTask(taskId);
            System.out.printf("✅ 任务已取消: %s\n", task.getTitle());
        }
    }

    /**
     * 更新进度
     */
    @Component
    @RequiredArgsConstructor
    @Command(name = "progress", description = "更新任务进度")
    static class ProgressCommand implements Runnable {

        private final DailyTaskService dailyTaskService;

        @Parameters(index = "0", description = "任务 ID")
        private String taskId;

        @Parameters(index = "1", description = "进度 (0-100)")
        private Integer progress;

        @Override
        public void run() {
            TaskDTO task = dailyTaskService.updateProgress(taskId, progress);
            System.out.printf("✅ 进度已更新: %s -> %d%%\n", task.getTitle(), progress);
        }
    }

    /**
     * 删除任务
     */
    @Component
    @RequiredArgsConstructor
    @Command(name = "delete", description = "删除任务")
    static class DeleteCommand implements Runnable {

        private final DailyTaskService dailyTaskService;

        @Parameters(index = "0", description = "任务 ID")
        private String taskId;

        @Override
        public void run() {
            dailyTaskService.deleteTask(taskId);
            System.out.println("✅ 任务已删除");
        }
    }
}
