#!/bin/bash
# [AI] 2026-02-23 kxshi: 数据迁移验证脚本

echo "========================================="
echo "TaskManager 数据迁移验证"
echo "========================================="
echo ""

# 1. 备份现有数据
echo "[1/5] 备份现有数据..."
if [ ! -d "../data-backup" ]; then
    cp -r ../data ../data-backup
    echo "✓ 数据已备份到 data-backup 目录"
else
    echo "✓ 备份目录已存在，跳过"
fi
echo ""

# 2. 清理数据库
echo "[2/5] 清理测试数据库..."
if [ -d "./database" ]; then
    rm -rf ./database
    echo "✓ 数据库已清理"
fi
echo ""

# 3. 编译项目
echo "[3/5] 编译项目..."
mvn clean package -DskipTests -q
if [ $? -ne 0 ]; then
    echo "✗ 编译失败"
    exit 1
fi
echo "✓ 编译成功"
echo ""

# 4. 导入示例数据
echo "[4/5] 导入示例数据..."
echo "导入文件: ../data/daily/2026-02-02.md"
java -jar target/taskmanager-springboot-1.0.0.jar markdown import ../data/daily/2026-02-02.md
echo ""

# 5. 验证导入结果
echo "[5/5] 验证导入结果..."
echo ""
echo "查询 2026-02-02 的任务:"
java -jar target/taskmanager-springboot-1.0.0.jar daily list -d 2026-02-02
echo ""

echo "========================================="
echo "迁移验证完成！"
echo ""
echo "下一步操作:"
echo "1. 启动 Web 应用: mvn spring-boot:run"
echo "2. 访问 API: curl http://localhost:5001/api/daily?date=2026-02-02"
echo "3. 访问控制台: http://localhost:5001/h2-console"
echo "========================================="
