#!/bin/bash
# [AI] 2026-02-22 kxshi: REST API 快速测试脚本

BASE_URL="http://localhost:5001"
TODAY=$(date +%Y-%m-%d)

echo "========================================="
echo "TaskManager Spring Boot API 测试"
echo "========================================="
echo ""

# 测试1: 获取今天的日任务
echo "1. 获取今天的日任务 (GET /api/daily)"
curl -s "${BASE_URL}/api/daily?date=${TODAY}" | json_pp
echo ""
echo ""

# 测试2: 添加日任务
echo "2. 添加日任务 (POST /api/daily)"
TASK_RESPONSE=$(curl -s -X POST "${BASE_URL}/api/daily" \
  -H "Content-Type: application/json" \
  -d "{
    \"date\": \"${TODAY}\",
    \"title\": \"测试任务 - API 自动创建\",
    \"priority\": \"紧急重要\",
    \"description\": \"这是通过 REST API 创建的测试任务\"
  }")
echo "$TASK_RESPONSE" | json_pp

TASK_ID=$(echo "$TASK_RESPONSE" | grep -o '"id":"[^"]*"' | cut -d'"' -f4)
echo ""
echo "创建的任务 ID: $TASK_ID"
echo ""

# 测试3: 开始任务
if [ -n "$TASK_ID" ]; then
  echo "3. 开始任务 (PUT /api/daily/${TASK_ID})"
  curl -s -X PUT "${BASE_URL}/api/daily/${TASK_ID}" \
    -H "Content-Type: application/json" \
    -d '{"action": "start"}' | json_pp
  echo ""
  echo ""

  # 测试4: 更新进度
  echo "4. 更新任务进度到 50% (PUT /api/daily/${TASK_ID})"
  curl -s -X PUT "${BASE_URL}/api/daily/${TASK_ID}" \
    -H "Content-Type: application/json" \
    -d '{"action": "progress", "progress": 50}' | json_pp
  echo ""
  echo ""

  # 测试5: 添加备注
  echo "5. 添加备注 (PUT /api/daily/${TASK_ID})"
  curl -s -X PUT "${BASE_URL}/api/daily/${TASK_ID}" \
    -H "Content-Type: application/json" \
    -d '{"action": "note", "note": "进展顺利，预计今天完成"}' | json_pp
  echo ""
  echo ""

  # 测试6: 完成任务
  echo "6. 完成任务 (PUT /api/daily/${TASK_ID})"
  curl -s -X PUT "${BASE_URL}/api/daily/${TASK_ID}" \
    -H "Content-Type: application/json" \
    -d '{"action": "done"}' | json_pp
  echo ""
  echo ""
fi

# 测试7: 周任务测试
YEAR=$(date +%Y)
WEEK=$(date +%V)

echo "7. 获取本周的周任务 (GET /api/weekly?year=${YEAR}&week=${WEEK})"
curl -s "${BASE_URL}/api/weekly?year=${YEAR}&week=${WEEK}" | json_pp
echo ""
echo ""

echo "8. 添加周任务"
curl -s -X POST "${BASE_URL}/api/weekly" \
  -H "Content-Type: application/json" \
  -d "{
    \"year\": ${YEAR},
    \"week\": ${WEEK},
    \"title\": \"本周测试任务\",
    \"priority\": \"不紧急重要\",
    \"description\": \"周任务测试\"
  }" | json_pp
echo ""
echo ""

echo "9. 添加周目标"
curl -s -X POST "${BASE_URL}/api/weekly/goals" \
  -H "Content-Type: application/json" \
  -d "{
    \"year\": ${YEAR},
    \"week\": ${WEEK},
    \"description\": \"完成 Spring Boot 迁移核心功能\"
  }"
echo ""
echo ""

echo "10. 获取周目标列表"
curl -s "${BASE_URL}/api/weekly/goals?year=${YEAR}&week=${WEEK}" | json_pp
echo ""
echo ""

echo "========================================="
echo "测试完成！"
echo "访问 H2 控制台查看数据库: ${BASE_URL}/h2-console"
echo "========================================="
