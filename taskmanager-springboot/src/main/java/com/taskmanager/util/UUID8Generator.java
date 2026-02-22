// [AI] 2026-02-22 kxshi: UUID 前8位生成器
package com.taskmanager.util;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.id.IdentifierGenerator;

import java.util.UUID;

/**
 * UUID 前8位十六进制生成器
 *
 * 生成格式：8位十六进制字符串
 * 示例：abc12345
 */
public class UUID8Generator implements IdentifierGenerator {

    @Override
    public Object generate(SharedSessionContractImplementor session, Object object) {
        return UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 8);
    }
}
