// [AI] 2026-02-22 kxshi: Spring Boot 应用启动测试
package com.taskmanager;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Spring Boot 应用启动测试
 */
@SpringBootTest
@ActiveProfiles("test")
class TaskManagerApplicationTests {

    @Test
    void contextLoads() {
        // 测试 Spring Context 能够正常加载
    }
}
