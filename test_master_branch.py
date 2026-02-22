#!/usr/bin/env python3
"""测试主分支（未修复）的行为"""
# [AI] 2026-02-22 kxshi: 测试主分支以对比热修复效果

import unittest
from app import app as flask_app

class TestMasterBranch(unittest.TestCase):
    """测试主分支的日期处理"""

    def setUp(self):
        """测试前准备"""
        self.app = flask_app
        self.app.config['TESTING'] = True
        self.client = self.app.test_client()

    def test_invalid_date_no_error_handling(self):
        """主分支：无效日期会导致 500 错误（未处理）"""
        print("\n[主分支测试] 无效日期: 2026-13-01")
        response = self.client.get('/api/daily?date=2026-13-01')

        print(f"  状态码: {response.status_code}")
        if response.status_code == 500:
            print("  [预期行为] 返回 500 Internal Server Error（未捕获异常）")
        elif response.status_code == 400:
            print("  [意外] 返回 400（说明已经有错误处理）")

        # 主分支应该返回 500，因为没有错误处理
        self.assertEqual(response.status_code, 500,
                        "主分支应该返回 500（未处理的 ValueError）")

if __name__ == '__main__':
    print("=" * 60)
    print("主分支测试（未修复版本）")
    print("=" * 60)
    unittest.main(verbosity=2)
