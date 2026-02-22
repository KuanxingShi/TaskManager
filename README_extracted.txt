=== Reading PDF: c:\projects\TaskManager\README.pdf ===

Total pages: 2


--- Page 1 ---

TaskManager
基于 Markdown 的任务管理系统，支持艾森豪威尔矩阵（四象限）任务分类，提供 CLI 和 Web
两种操作界面。
功能特性
四象限任务分类：紧急重要 / 紧急不重要 / 不紧急重要 / 不紧急不重要
每日 & 每周任务管理：独立的日/周视图与存储
任务结转：未完成任务自动结转到下一周期
进度追踪：支持百分比进度，自动更新任务状态
报告生成：按四象限统计的日报 / 周报
Markdown 存储：所有数据以人类可读的 Markdown 文件保存
安装
pip install -r requirements.txt
使用方式
CLI 界面
# nnnn
python main.py daily add "nnnn" --priority nnnn --tag nn
python main.py daily list
python main.py daily start <ID>
python main.py daily done <ID>
python main.py daily progress <ID> 50
# nnnn
python main.py weekly add "nnnn" --priority nnnn --due 02/05
python main.py weekly list
python main.py weekly goal add "nnnn"
# nn
python main.py report daily
python main.py report weekly
Web 界面
python app.py
访问 http://127.0.0.1:5001



--- Page 2 ---

项目结构
TaskManager/
nnn main.py # CLI nn
nnn app.py # Flask Web nn
nnn task_manager/ # nnnn
n nnn models.py # nnnn
n nnn storage.py # Markdown nnn
n nnn daily.py # nnnnnn
n nnn weekly.py # nnnnnn
n nnn report.py # nnnnn
nnn templates/ # HTML nn
nnn static/ # CSS / JS
nnn data/ # nnnnnMarkdown nnn
nnn reports/ # nnnnn
数据格式
任务以 Markdown 格式存储：
- [x] **nnnn** [nn:nnnn] [nn:100%]
- ID: `abc12345`
- nn: nnn
- nn: `nn` `bugfix`
环境变量
变量 说明 默认值
`TASKMANAGER_DIR` 数据存储根目录 当前目录
依赖
Python 3.8+
Flask >= 3.0
Click >= 8.0

