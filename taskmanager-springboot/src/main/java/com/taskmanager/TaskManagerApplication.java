// [AI] 2026-02-22 kxshi: Spring Boot 主应用入口
package com.taskmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * TaskManager Spring Boot 应用主入口
 *
 * 功能：
 * - 启动 Spring Boot Web 应用
 * - 启用定时任务 (Markdown 导出)
 * - 初始化 JPA 仓库和服务层
 */
@SpringBootApplication
@EnableScheduling
public class TaskManagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskManagerApplication.class, args);
    }
}
