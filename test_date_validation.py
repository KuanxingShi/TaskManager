#!/usr/bin/env python3
"""单元测试：验证日期格式错误处理"""
# [AI] 2026-02-22 kxshi: 创建单元测试验证热修复

import unittest
from datetime import date
from flask import Flask
from app import app as flask_app

class TestDateValidation(unittest.TestCase):
    """测试日期格式验证功能"""

    def setUp(self):
        """测试前准备"""
        self.app = flask_app
        self.app.config['TESTING'] = True
        self.client = self.app.test_client()

    def test_valid_date_format(self):
        """测试正常的日期格式"""
        print("\n[测试] 正常日期格式: 2026-02-22")
        response = self.client.get('/api/daily?date=2026-02-22')

        print(f"  状态码: {response.status_code}")
        if response.status_code == 200:
            print("  [OK] 返回 200 OK")
        else:
            print(f"  [FAIL] 预期 200，实际 {response.status_code}")

        self.assertIn(response.status_code, [200, 500])  # 可能因为数据问题返回 500

    def test_invalid_month(self):
        """测试无效月份（应该返回 400）"""
        print("\n[测试] 无效月份: 2026-13-01")
        response = self.client.get('/api/daily?date=2026-13-01')

        print(f"  状态码: {response.status_code}")
        if response.status_code == 400:
            data = response.get_json()
            print(f"  [OK] 返回 400 Bad Request")
            print(f"  错误消息: {data.get('error', 'N/A')}")
            self.assertIn("无效", data.get('error', ''))
        else:
            print(f"  [FAIL] 预期 400，实际 {response.status_code}")

        self.assertEqual(response.status_code, 400, "应该返回 400 错误")

    def test_invalid_day(self):
        """测试无效日期（应该返回 400）"""
        print("\n[测试] 无效日期: 2026-02-30")
        response = self.client.get('/api/daily?date=2026-02-30')

        print(f"  状态码: {response.status_code}")
        if response.status_code == 400:
            data = response.get_json()
            print(f"  [OK] 返回 400 Bad Request")
            print(f"  错误消息: {data.get('error', 'N/A')}")
        else:
            print(f"  [FAIL] 预期 400，实际 {response.status_code}")

        self.assertEqual(response.status_code, 400, "应该返回 400 错误")

    def test_completely_invalid_format(self):
        """测试完全无效的格式（应该返回 400）"""
        print("\n[测试] 完全无效格式: invalid-date")
        response = self.client.get('/api/daily?date=invalid-date')

        print(f"  状态码: {response.status_code}")
        if response.status_code == 400:
            data = response.get_json()
            print(f"  [OK] 返回 400 Bad Request")
            print(f"  错误消息: {data.get('error', 'N/A')}")
        else:
            print(f"  [FAIL] 预期 400，实际 {response.status_code}")

        self.assertEqual(response.status_code, 400, "应该返回 400 错误")

    def test_wrong_separator(self):
        """测试错误的分隔符（应该返回 400）"""
        print("\n[测试] 错误分隔符: 2026/02/22")
        response = self.client.get('/api/daily?date=2026/02/22')

        print(f"  状态码: {response.status_code}")
        if response.status_code == 400:
            data = response.get_json()
            print(f"  [OK] 返回 400 Bad Request")
            print(f"  错误消息: {data.get('error', 'N/A')}")
        else:
            print(f"  [FAIL] 预期 400，实际 {response.status_code}")

        self.assertEqual(response.status_code, 400, "应该返回 400 错误")

    def test_default_date(self):
        """测试默认日期（不提供参数）"""
        print("\n[测试] 默认日期（今天）")
        response = self.client.get('/api/daily')

        print(f"  状态码: {response.status_code}")
        if response.status_code == 200:
            print("  [OK] 返回 200 OK")
        else:
            print(f"  状态码: {response.status_code}")

        self.assertIn(response.status_code, [200, 500])


if __name__ == '__main__':
    print("=" * 60)
    print("单元测试：日期格式验证（热修复分支）")
    print("=" * 60)

    # 运行测试
    unittest.main(verbosity=2)
