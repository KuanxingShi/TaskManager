// [AI] 2026-02-22 kxshi: Markdown 导入导出服务实现
package com.taskmanager.service.impl;

import com.taskmanager.domain.Task;
import com.taskmanager.domain.WeeklyGoal;
import com.taskmanager.domain.enums.TaskType;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.repository.WeeklyGoalRepository;
import com.taskmanager.service.MarkdownService;
import com.taskmanager.util.DateUtils;
import com.taskmanager.util.MarkdownGenerator;
import com.taskmanager.util.MarkdownParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

/**
 * Markdown 导入导出服务实现
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MarkdownServiceImpl implements MarkdownService {

    private final TaskRepository taskRepository;
    private final WeeklyGoalRepository weeklyGoalRepository;

    @Value("${taskmanager.data-dir:./data}")
    private String dataDir;

    @Override
    @Transactional(readOnly = true)
    public void exportDailyTasks(LocalDate date) throws IOException {
        log.info("导出日任务: {}", date);

        // 查询任务
        List<Task> tasks = taskRepository.findByTaskTypeAndTaskDateOrderByDisplayOrderAsc(
                TaskType.DAILY, date);

        // 生成 Markdown
        String markdown = MarkdownGenerator.generateDailyMarkdown(date, tasks);

        // 写入文件
        Path filePath = getDailyFilePath(date);
        Files.createDirectories(filePath.getParent());
        Files.writeString(filePath, markdown);

        log.info("导出完成: {} ({} 个任务)", filePath, tasks.size());
    }

    @Override
    @Transactional(readOnly = true)
    public void exportWeeklyTasks(int year, int week) throws IOException {
        log.info("导出周任务: {}-W{}", year, week);

        // 查询任务
        List<Task> tasks = taskRepository.findByTaskTypeAndTaskYearAndTaskWeekOrderByDisplayOrderAsc(
                TaskType.WEEKLY, year, week);

        // 查询周目标
        List<WeeklyGoal> goals = weeklyGoalRepository.findByGoalYearAndGoalWeekOrderByGoalIndexAsc(
                year, week);

        // 生成 Markdown
        String markdown = MarkdownGenerator.generateWeeklyMarkdown(year, week, tasks, goals);

        // 写入文件
        Path filePath = getWeeklyFilePath(year, week);
        Files.createDirectories(filePath.getParent());
        Files.writeString(filePath, markdown);

        log.info("导出完成: {} ({} 个任务, {} 个目标)", filePath, tasks.size(), goals.size());
    }

    @Override
    @Transactional
    public void importDailyTasks(Path filePath) throws IOException {
        log.info("导入日任务文件: {}", filePath);

        // 从文件名提取日期
        LocalDate date = MarkdownParser.extractDateFromFilename(filePath.getFileName().toString());

        // 读取文件
        String content = Files.readString(filePath);

        // 解析任务
        List<Task> tasks = MarkdownParser.parseTasks(content, TaskType.DAILY, date, null, null);

        // 删除现有数据（可选，根据需求决定）
        // taskRepository.deleteByTaskTypeAndTaskDate(TaskType.DAILY, date);

        // 保存任务
        int saved = 0;
        for (Task task : tasks) {
            // 检查是否已存在（根据 ID）
            if (task.getId() != null && taskRepository.existsById(task.getId())) {
                log.debug("任务已存在，跳过: {}", task.getId());
                continue;
            }
            taskRepository.save(task);
            saved++;
        }

        log.info("导入完成: {} 个任务 (跳过 {} 个已存在)", saved, tasks.size() - saved);
    }

    @Override
    @Transactional
    public void importWeeklyTasks(Path filePath) throws IOException {
        log.info("导入周任务文件: {}", filePath);

        // 从文件名提取年份和周数
        int[] weekInfo = MarkdownParser.extractWeekFromFilename(filePath.getFileName().toString());
        int year = weekInfo[0];
        int week = weekInfo[1];

        // 读取文件
        String content = Files.readString(filePath);

        // 解析任务
        List<Task> tasks = MarkdownParser.parseTasks(content, TaskType.WEEKLY, null, year, week);

        // 解析周目标
        List<WeeklyGoal> goals = MarkdownParser.parseGoals(content, year, week);

        // 保存任务
        int savedTasks = 0;
        for (Task task : tasks) {
            if (task.getId() != null && taskRepository.existsById(task.getId())) {
                log.debug("任务已存在，跳过: {}", task.getId());
                continue;
            }
            taskRepository.save(task);
            savedTasks++;
        }

        // 保存周目标
        int savedGoals = 0;
        for (WeeklyGoal goal : goals) {
            weeklyGoalRepository.save(goal);
            savedGoals++;
        }

        log.info("导入完成: {} 个任务, {} 个目标", savedTasks, savedGoals);
    }

    @Override
    @Transactional
    public void importAllFromDirectory(Path directory) throws IOException {
        log.info("批量导入目录: {}", directory);

        if (!Files.exists(directory) || !Files.isDirectory(directory)) {
            throw new IllegalArgumentException("目录不存在: " + directory);
        }

        int dailyCount = 0;
        int weeklyCount = 0;

        // 导入日任务
        Path dailyDir = directory.resolve("daily");
        if (Files.exists(dailyDir)) {
            try (Stream<Path> files = Files.list(dailyDir)) {
                List<Path> mdFiles = files
                        .filter(f -> f.toString().endsWith(".md"))
                        .toList();

                for (Path file : mdFiles) {
                    try {
                        importDailyTasks(file);
                        dailyCount++;
                    } catch (Exception e) {
                        log.error("导入日任务文件失败: {}", file, e);
                    }
                }
            }
        }

        // 导入周任务
        Path weeklyDir = directory.resolve("weekly");
        if (Files.exists(weeklyDir)) {
            try (Stream<Path> files = Files.list(weeklyDir)) {
                List<Path> mdFiles = files
                        .filter(f -> f.toString().endsWith(".md"))
                        .toList();

                for (Path file : mdFiles) {
                    try {
                        importWeeklyTasks(file);
                        weeklyCount++;
                    } catch (Exception e) {
                        log.error("导入周任务文件失败: {}", file, e);
                    }
                }
            }
        }

        log.info("批量导入完成: {} 个日任务文件, {} 个周任务文件", dailyCount, weeklyCount);
    }

    @Override
    public void exportYesterdayTasks() throws IOException {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        exportDailyTasks(yesterday);
    }

    @Override
    public void exportLastWeekTasks() throws IOException {
        int[] lastWeek = DateUtils.getWeeksAgo(
                DateUtils.getIsoYear(LocalDate.now()),
                DateUtils.getIsoWeek(LocalDate.now()),
                1
        );
        exportWeeklyTasks(lastWeek[0], lastWeek[1]);
    }

    /**
     * 获取日任务文件路径
     */
    private Path getDailyFilePath(LocalDate date) {
        return Paths.get(dataDir, "daily", date.toString() + ".md");
    }

    /**
     * 获取周任务文件路径
     */
    private Path getWeeklyFilePath(int year, int week) {
        return Paths.get(dataDir, "weekly", String.format("%d-W%02d.md", year, week));
    }
}
