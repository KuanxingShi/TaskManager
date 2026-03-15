// [AI] 2026-02-22 kxshi: 周任务 CLI 命令
package com.taskmanager.cli;

import com.taskmanager.dto.TaskDTO;
import com.taskmanager.service.WeeklyTaskService;
import com.taskmanager.util.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.util.Arrays;
import java.util.List;

/**
 * 周任务 CLI 命令组
 */
@Component
@RequiredArgsConstructor
@Command(
        name = "weekly",
        description = "周任务管理命令",
        subcommands = {
                WeeklyCommand.ListCommand.class,
                WeeklyCommand.AddCommand.class,
                WeeklyCommand.GoalCommand.class
        }
)
public class WeeklyCommand {

    /**
     * 列出周任务
     */
    @Component
    @RequiredArgsConstructor
    @Command(name = "list", description = "列出周任务")
    static class ListCommand implements Runnable {

        private final WeeklyTaskService weeklyTaskService;

        @Option(names = {"-y", "--year"}, description = "年份")
        private Integer year;

        @Option(names = {"-w", "--week"}, description = "周数")
        private Integer week;

        @Override
        public void run() {
            int[] currentWeek = DateUtils.currentWeek();
            int targetYear = year != null ? year : currentWeek[0];
            int targetWeek = week != null ? week : currentWeek[1];

            List<TaskDTO> tasks = weeklyTaskService.getWeeklyTasks(targetYear, targetWeek);
            List<String> goals = weeklyTaskService.getGoals(targetYear, targetWeek);

            System.out.println("\n========================================");
            System.out.printf("每周任务 - %d年第%d周\n", targetYear, targetWeek);
            System.out.println("========================================\n");

            // 本周目标
            System.out.println("## 本周目标\n");
            if (goals.isEmpty()) {
                System.out.println("  *暂无目标*\n");
            } else {
                for (String goal : goals) {
                    System.out.println("  " + goal);
                }
                System.out.println();
            }

            // 任务列表
            System.out.println("## 任务列表\n");
            if (tasks.isEmpty()) {
                System.out.println("  *暂无任务*\n");
            } else {
                for (TaskDTO task : tasks) {
                    String marker = getStatusMarker(task.getStatus());
                    System.out.printf("  [%s] %s [%s] [%d%%]\n",
                            marker, task.getTitle(), task.getPriority(), task.getProgress());
                    System.out.printf("      ID: %s\n", task.getId());
                }
                System.out.println();
            }

            // 统计
            long total = tasks.size();
            long done = tasks.stream().filter(t -> "DONE".equals(t.getStatus())).count();
            if (total > 0) {
                System.out.printf("完成率: %.1f%% (%d/%d)\n", (done * 100.0) / total, done, total);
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
    }

    /**
     * 添加周任务
     */
    @Component
    @RequiredArgsConstructor
    @Command(name = "add", description = "添加周任务")
    static class AddCommand implements Runnable {

        private final WeeklyTaskService weeklyTaskService;

        @Parameters(index = "0", description = "任务标题")
        private String title;

        @Option(names = {"-y", "--year"}, description = "年份")
        private Integer year;

        @Option(names = {"-w", "--week"}, description = "周数")
        private Integer week;

        @Option(names = {"-p", "--priority"}, description = "优先级")
        private String priority = "不紧急不重要";

        @Option(names = {"-t", "--tags"}, description = "标签 (逗号分隔)", split = ",")
        private String[] tags;

        @Option(names = {"--desc"}, description = "任务描述")
        private String description;

        @Override
        public void run() {
            int[] currentWeek = DateUtils.currentWeek();
            int targetYear = year != null ? year : currentWeek[0];
            int targetWeek = week != null ? week : currentWeek[1];

            List<String> tagList = tags != null ? Arrays.asList(tags) : null;

            TaskDTO task = weeklyTaskService.addTask(targetYear, targetWeek,
                    title, priority, tagList, description);

            System.out.println("✅ 周任务添加成功！");
            System.out.printf("   ID: %s\n", task.getId());
            System.out.printf("   标题: %s\n", task.getTitle());
            System.out.printf("   周: %d年第%d周\n", targetYear, targetWeek);
            System.out.println();
        }
    }

    /**
     * 周目标管理
     */
    @Component
    @RequiredArgsConstructor
    @Command(
            name = "goal",
            description = "周目标管理",
            subcommands = {
                    GoalCommand.AddGoalCommand.class,
                    GoalCommand.DoneGoalCommand.class,
                    GoalCommand.ListGoalCommand.class
            }
    )
    static class GoalCommand {

        /**
         * 添加周目标
         */
        @Component
        @RequiredArgsConstructor
        @Command(name = "add", description = "添加周目标")
        static class AddGoalCommand implements Runnable {

            private final WeeklyTaskService weeklyTaskService;

            @Parameters(index = "0", description = "目标描述")
            private String description;

            @Option(names = {"-y", "--year"}, description = "年份")
            private Integer year;

            @Option(names = {"-w", "--week"}, description = "周数")
            private Integer week;

            @Override
            public void run() {
                int[] currentWeek = DateUtils.currentWeek();
                int targetYear = year != null ? year : currentWeek[0];
                int targetWeek = week != null ? week : currentWeek[1];

                weeklyTaskService.addGoal(targetYear, targetWeek, description);
                System.out.println("✅ 周目标添加成功: " + description);
            }
        }

        /**
         * 完成周目标
         */
        @Component
        @RequiredArgsConstructor
        @Command(name = "done", description = "完成周目标")
        static class DoneGoalCommand implements Runnable {

            private final WeeklyTaskService weeklyTaskService;

            @Parameters(index = "0", description = "目标索引")
            private Integer index;

            @Option(names = {"-y", "--year"}, description = "年份")
            private Integer year;

            @Option(names = {"-w", "--week"}, description = "周数")
            private Integer week;

            @Override
            public void run() {
                int[] currentWeek = DateUtils.currentWeek();
                int targetYear = year != null ? year : currentWeek[0];
                int targetWeek = week != null ? week : currentWeek[1];

                weeklyTaskService.completeGoal(targetYear, targetWeek, index);
                System.out.println("✅ 周目标已完成");
            }
        }

        /**
         * 列出周目标
         */
        @Component
        @RequiredArgsConstructor
        @Command(name = "list", description = "列出周目标")
        static class ListGoalCommand implements Runnable {

            private final WeeklyTaskService weeklyTaskService;

            @Option(names = {"-y", "--year"}, description = "年份")
            private Integer year;

            @Option(names = {"-w", "--week"}, description = "周数")
            private Integer week;

            @Override
            public void run() {
                int[] currentWeek = DateUtils.currentWeek();
                int targetYear = year != null ? year : currentWeek[0];
                int targetWeek = week != null ? week : currentWeek[1];

                List<String> goals = weeklyTaskService.getGoals(targetYear, targetWeek);

                System.out.printf("\n本周目标 - %d年第%d周\n\n", targetYear, targetWeek);
                if (goals.isEmpty()) {
                    System.out.println("*暂无目标*\n");
                } else {
                    for (String goal : goals) {
                        System.out.println("  " + goal);
                    }
                    System.out.println();
                }
            }
        }
    }
}
