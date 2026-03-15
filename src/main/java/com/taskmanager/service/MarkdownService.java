// [AI] 2026-02-22 kxshi: Markdown 导入导出服务接口
package com.taskmanager.service;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Markdown 导入导出服务
 */
public interface MarkdownService {

    /**
     * 导出日任务到 Markdown 文件
     */
    void exportDailyTasks(LocalDate date) throws IOException;

    /**
     * 导出周任务到 Markdown 文件
     */
    void exportWeeklyTasks(int year, int week) throws IOException;

    /**
     * 从 Markdown 文件导入日任务
     */
    void importDailyTasks(Path filePath) throws IOException;

    /**
     * 从 Markdown 文件导入周任务
     */
    void importWeeklyTasks(Path filePath) throws IOException;

    /**
     * 批量导入目录下的所有 Markdown 文件
     */
    void importAllFromDirectory(Path directory) throws IOException;

    /**
     * 导出前一天的日任务（定时任务使用）
     */
    void exportYesterdayTasks() throws IOException;

    /**
     * 导出上周的周任务（定时任务使用）
     */
    void exportLastWeekTasks() throws IOException;
}
