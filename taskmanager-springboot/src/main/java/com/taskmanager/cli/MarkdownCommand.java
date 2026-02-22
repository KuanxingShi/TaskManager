// [AI] 2026-02-22 kxshi: Markdown 导入导出 CLI 命令
package com.taskmanager.cli;

import com.taskmanager.service.MarkdownService;
import com.taskmanager.util.DateUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.nio.file.Paths;
import java.time.LocalDate;

/**
 * Markdown 导入导出 CLI 命令
 */
@Component
@RequiredArgsConstructor
@Command(
        name = "markdown",
        description = "Markdown 导入导出命令",
        subcommands = {
                MarkdownCommand.ExportCommand.class,
                MarkdownCommand.ImportCommand.class
        }
)
public class MarkdownCommand {

    /**
     * 导出命令
     */
    @Component
    @RequiredArgsConstructor
    @Command(name = "export", description = "导出任务到 Markdown 文件")
    static class ExportCommand implements Runnable {

        private final MarkdownService markdownService;

        @Option(names = {"-d", "--daily"}, description = "导出日任务 (日期: YYYY-MM-DD)")
        private String dailyDate;

        @Option(names = {"-w", "--weekly"}, description = "导出周任务 (格式: YYYY-WNN)")
        private String weeklyId;

        @Option(names = {"--yesterday"}, description = "导出前一天的日任务")
        private boolean yesterday;

        @Option(names = {"--lastweek"}, description = "导出上周的周任务")
        private boolean lastweek;

        @Override
        public void run() {
            try {
                if (dailyDate != null) {
                    LocalDate date = LocalDate.parse(dailyDate);
                    markdownService.exportDailyTasks(date);
                    System.out.println("✅ 日任务导出成功: " + date);
                } else if (weeklyId != null) {
                    int[] weekInfo = parseWeekId(weeklyId);
                    markdownService.exportWeeklyTasks(weekInfo[0], weekInfo[1]);
                    System.out.printf("✅ 周任务导出成功: %d-W%02d\n", weekInfo[0], weekInfo[1]);
                } else if (yesterday) {
                    markdownService.exportYesterdayTasks();
                    System.out.println("✅ 前一天日任务导出成功");
                } else if (lastweek) {
                    markdownService.exportLastWeekTasks();
                    System.out.println("✅ 上周周任务导出成功");
                } else {
                    // 默认导出今天
                    LocalDate today = DateUtils.today();
                    markdownService.exportDailyTasks(today);
                    System.out.println("✅ 日任务导出成功: " + today);
                }
            } catch (Exception e) {
                System.err.println("❌ 导出失败: " + e.getMessage());
                e.printStackTrace();
            }
        }

        private int[] parseWeekId(String weekId) {
            // 格式: YYYY-WNN
            String[] parts = weekId.split("-W");
            return new int[]{
                    Integer.parseInt(parts[0]),
                    Integer.parseInt(parts[1])
            };
        }
    }

    /**
     * 导入命令
     */
    @Component
    @RequiredArgsConstructor
    @Command(name = "import", description = "从 Markdown 文件导入任务")
    static class ImportCommand implements Runnable {

        private final MarkdownService markdownService;

        @Parameters(index = "0", description = "文件或目录路径")
        private String path;

        @Option(names = {"--all"}, description = "导入目录下的所有文件")
        private boolean all;

        @Override
        public void run() {
            try {
                if (all) {
                    markdownService.importAllFromDirectory(Paths.get(path));
                    System.out.println("✅ 批量导入成功");
                } else {
                    // 根据文件名判断是日任务还是周任务
                    String filename = Paths.get(path).getFileName().toString();
                    if (filename.contains("-W")) {
                        markdownService.importWeeklyTasks(Paths.get(path));
                        System.out.println("✅ 周任务导入成功");
                    } else {
                        markdownService.importDailyTasks(Paths.get(path));
                        System.out.println("✅ 日任务导入成功");
                    }
                }
            } catch (Exception e) {
                System.err.println("❌ 导入失败: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}
