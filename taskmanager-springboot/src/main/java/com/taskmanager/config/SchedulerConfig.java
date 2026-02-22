// [AI] 2026-02-22 kxshi: 定时任务配置
package com.taskmanager.config;

import com.taskmanager.service.MarkdownService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

import java.io.IOException;

/**
 * 定时任务配置
 *
 * 自动导出任务到 Markdown 文件：
 * - 每日凌晨2点：导出前一天的日任务
 * - 每周一凌晨3点：导出上周的周任务
 */
@Configuration
@ConditionalOnProperty(
        prefix = "taskmanager.markdown",
        name = "export-enabled",
        havingValue = "true",
        matchIfMissing = false
)
@RequiredArgsConstructor
@Slf4j
public class SchedulerConfig {

    private final MarkdownService markdownService;

    /**
     * 每日凌晨2点导出前一天的日任务
     */
    @Scheduled(cron = "${taskmanager.markdown.daily-cron:0 0 2 * * ?}")
    public void exportDailyTasksScheduled() {
        try {
            log.info("开始定时导出前一天的日任务");
            markdownService.exportYesterdayTasks();
            log.info("定时导出日任务完成");
        } catch (IOException e) {
            log.error("定时导出日任务失败", e);
        }
    }

    /**
     * 每周一凌晨3点导出上周的周任务
     */
    @Scheduled(cron = "${taskmanager.markdown.weekly-cron:0 0 3 ? * MON}")
    public void exportWeeklyTasksScheduled() {
        try {
            log.info("开始定时导出上周的周任务");
            markdownService.exportLastWeekTasks();
            log.info("定时导出周任务完成");
        } catch (IOException e) {
            log.error("定时导出周任务失败", e);
        }
    }
}
