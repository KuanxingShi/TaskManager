// [AI] 2026-02-22 kxshi: 任务状态枚举
package com.taskmanager.domain.enums;

/**
 * 任务状态枚举
 *
 * 对应 Markdown 格式：
 * - TODO: [ ] 待办
 * - IN_PROGRESS: [~] 进行中
 * - DONE: [x] 已完成
 * - CANCELLED: [-] 已取消
 */
public enum TaskStatus {
    TODO(" "),          // 待办
    IN_PROGRESS("~"),   // 进行中
    DONE("x"),          // 已完成
    CANCELLED("-");     // 已取消

    private final String markdownSymbol;

    TaskStatus(String markdownSymbol) {
        this.markdownSymbol = markdownSymbol;
    }

    public String getMarkdownSymbol() {
        return markdownSymbol;
    }

    /**
     * 根据 Markdown 符号解析状态
     */
    public static TaskStatus fromMarkdown(String symbol) {
        for (TaskStatus status : values()) {
            if (status.markdownSymbol.equals(symbol)) {
                return status;
            }
        }
        return TODO; // 默认待办
    }
}
