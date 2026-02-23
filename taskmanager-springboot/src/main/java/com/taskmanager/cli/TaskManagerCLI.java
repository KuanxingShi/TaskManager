// [AI] 2026-02-22 kxshi: CLI 主命令入口
package com.taskmanager.cli;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.stereotype.Component;
import picocli.CommandLine;
import picocli.CommandLine.Command;

/**
 * TaskManager CLI 主命令
 *
 * 使用方式：
 * java -jar app.jar daily list
 * java -jar app.jar weekly add "周任务"
 */
@Component
@Command(
        name = "taskmanager",
        description = "TaskManager 任务管理系统 CLI",
        subcommands = {
                DailyCommand.class,
                WeeklyCommand.class,
                MarkdownCommand.class
        }
)
public class TaskManagerCLI implements CommandLineRunner, ExitCodeGenerator {

    private int exitCode;

    @Override
    public void run(String... args) throws Exception {
        // 测试环境下不运行 CLI
        if (isTestEnvironment()) {
            return;
        }

        // 如果没有参数或参数是 "web"，则启动 Web 应用
        if (args.length == 0 || "web".equals(args[0])) {
            return; // 继续启动 Spring Boot Web 应用
        }

        // 执行 CLI 命令
        CommandLine commandLine = new CommandLine(this);
        exitCode = commandLine.execute(args);

        // CLI 模式下退出应用
        System.exit(exitCode);
    }

    @Override
    public int getExitCode() {
        return exitCode;
    }

    /**
     * 检查是否为测试环境
     */
    private boolean isTestEnvironment() {
        // 通过堆栈跟踪检测是否在测试环境
        for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
            if (element.getClassName().contains("junit") ||
                element.getClassName().contains("TestRunner") ||
                element.getClassName().contains("MockMvc")) {
                return true;
            }
        }
        return false;
    }
}
