// [AI] 2026-02-22 kxshi: Markdown 导入导出 REST API
package com.taskmanager.controller;

import com.taskmanager.service.MarkdownService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.Map;

/**
 * Markdown 导入导出 REST API
 */
@RestController
@RequestMapping("/api/markdown")
@RequiredArgsConstructor
public class MarkdownController {

    private final MarkdownService markdownService;

    /**
     * 导出日任务
     * POST /api/markdown/export/daily?date=YYYY-MM-DD
     */
    @PostMapping("/export/daily")
    public ResponseEntity<Map<String, String>> exportDailyTasks(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        try {
            markdownService.exportDailyTasks(date);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "日任务导出成功: " + date
            ));
        } catch (IOException e) {
            return ResponseEntity.status(500).body(Map.of(
                    "status", "error",
                    "message", "导出失败: " + e.getMessage()
            ));
        }
    }

    /**
     * 导出周任务
     * POST /api/markdown/export/weekly?year=YYYY&week=WN
     */
    @PostMapping("/export/weekly")
    public ResponseEntity<Map<String, String>> exportWeeklyTasks(
            @RequestParam Integer year,
            @RequestParam Integer week) {
        try {
            markdownService.exportWeeklyTasks(year, week);
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", String.format("周任务导出成功: %d-W%02d", year, week)
            ));
        } catch (IOException e) {
            return ResponseEntity.status(500).body(Map.of(
                    "status", "error",
                    "message", "导出失败: " + e.getMessage()
            ));
        }
    }

    /**
     * 导出前一天的日任务
     * POST /api/markdown/export/yesterday
     */
    @PostMapping("/export/yesterday")
    public ResponseEntity<Map<String, String>> exportYesterdayTasks() {
        try {
            markdownService.exportYesterdayTasks();
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "前一天日任务导出成功"
            ));
        } catch (IOException e) {
            return ResponseEntity.status(500).body(Map.of(
                    "status", "error",
                    "message", "导出失败: " + e.getMessage()
            ));
        }
    }

    /**
     * 导出上周的周任务
     * POST /api/markdown/export/lastweek
     */
    @PostMapping("/export/lastweek")
    public ResponseEntity<Map<String, String>> exportLastWeekTasks() {
        try {
            markdownService.exportLastWeekTasks();
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "上周周任务导出成功"
            ));
        } catch (IOException e) {
            return ResponseEntity.status(500).body(Map.of(
                    "status", "error",
                    "message", "导出失败: " + e.getMessage()
            ));
        }
    }

    /**
     * 批量导入目录下的所有 Markdown 文件
     * POST /api/markdown/import/all?directory=/path/to/data
     */
    @PostMapping("/import/all")
    public ResponseEntity<Map<String, String>> importAllFromDirectory(
            @RequestParam String directory) {
        try {
            markdownService.importAllFromDirectory(Paths.get(directory));
            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "批量导入成功"
            ));
        } catch (IOException e) {
            return ResponseEntity.status(500).body(Map.of(
                    "status", "error",
                    "message", "导入失败: " + e.getMessage()
            ));
        }
    }
}
