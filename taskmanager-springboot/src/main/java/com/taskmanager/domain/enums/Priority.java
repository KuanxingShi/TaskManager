// [AI] 2026-02-22 kxshi: 四象限优先级枚举
package com.taskmanager.domain.enums;

/**
 * 四象限优先级枚举（基于艾森豪威尔矩阵）
 *
 * 优先级顺序：
 * 1. URGENT_IMPORTANT (紧急重要)
 * 2. URGENT_NOT_IMPORTANT (紧急不重要)
 * 3. NOT_URGENT_IMPORTANT (不紧急重要)
 * 4. NOT_URGENT_NOT_IMPORTANT (不紧急不重要)
 *
 * 兼容旧格式：
 * - 高 -> 紧急重要
 * - 中 -> 不紧急重要
 * - 低 -> 不紧急不重要
 */
public enum Priority {
    URGENT_IMPORTANT("紧急重要", 1),
    URGENT_NOT_IMPORTANT("紧急不重要", 2),
    NOT_URGENT_IMPORTANT("不紧急重要", 3),
    NOT_URGENT_NOT_IMPORTANT("不紧急不重要", 4);

    private final String displayName;
    private final int order;

    Priority(String displayName, int order) {
        this.displayName = displayName;
        this.order = order;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getOrder() {
        return order;
    }

    /**
     * 从中文名称解析优先级
     */
    public static Priority fromDisplayName(String name) {
        for (Priority priority : values()) {
            if (priority.displayName.equals(name)) {
                return priority;
            }
        }

        // 兼容旧格式
        switch (name) {
            case "高":
                return URGENT_IMPORTANT;
            case "中":
                return NOT_URGENT_IMPORTANT;
            case "低":
                return NOT_URGENT_NOT_IMPORTANT;
            default:
                return NOT_URGENT_NOT_IMPORTANT; // 默认最低优先级
        }
    }
}
