# Java 贪吃蛇（基础版）

这是最初的简单版本，仅包含贪吃蛇基础玩法；开始菜单、难度选择、暂停和最高分保存等增强功能未加入本版本。

## 功能列表

- 方向键控制蛇移动
- 吃到食物后蛇身变长，得分增加 10 分
- 撞墙或撞到自己身体后游戏结束
- 游戏结束后按空格重新开始

## 运行环境

- JDK 8 或以上版本
- Windows / macOS / Linux

## 项目结构

```text
JAVA贪吃蛇_基础版/
├── src/
│   └── SnakeGame.java      # 游戏源代码
├── .gitignore              # Git 忽略规则
├── 运行游戏.bat            # Windows 一键编译并启动
└── README.md
```

## 快速开始

### Windows 双击运行

双击 `运行游戏.bat`，脚本会自动编译并启动游戏。

### 命令行运行

在项目根目录打开终端：

```bash
javac -encoding UTF-8 -d classes src/SnakeGame.java
java -cp classes SnakeGame
```

## 操作说明

| 操作 | 按键 |
|---|---|
| 向上移动 | `↑` |
| 向下移动 | `↓` |
| 向左移动 | `←` |
| 向右移动 | `→` |
| 重新开始 | 游戏结束后按空格 |

## 主要技术点

- 类与对象
- 继承 `JPanel`，实现事件监听接口
- `LinkedList` 保存蛇身坐标
- `Timer` 定时器控制游戏移动
- 键盘事件监听
- `Graphics` 图形绘制
