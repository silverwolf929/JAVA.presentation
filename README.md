# Java 贪吃蛇（基础版）

这是最初的简单版本，仅包含贪吃蛇基础玩法；开始菜单、难度选择、最高分保存等增强功能未加入本版本。后续做了一轮小幅优化，见文末「优化记录」。

## 功能列表

- 方向键控制蛇移动
- 吃到食物后蛇身变长，得分增加 10 分
- 撞墙或撞到自己身体后游戏结束
- 游戏中按空格暂停/继续，游戏结束后按空格重新开始
- 界面实时显示当前分数

## 运行环境

- JDK 8 或以上版本
- Windows / macOS / Linux

注意：如果 `javac` 是 JDK 21 而命令行 `java` 是 Java 8，直接编译出的 class 是 Java 21 字节码，用 Java 8 启动会报 `UnsupportedClassVersionError`。所以编译统一加 `--release 8`，保证两边都能跑。

## 项目结构

```text
JAVA贪吃蛇_基础版/
├── src/
│   └── SnakeGame.java      # 游戏源代码
├── classes/                # 编译产物，运行时生成，已忽略
├── .gitignore              # Git 忽略规则
├── 运行游戏.bat            # Windows 一键编译并启动
└── README.md
```

## 快速开始

### Windows 双击运行

双击 `运行游戏.bat`，脚本每次都会重新编译（保证改动生效）并启动游戏；编译失败会给出提示并停止。

### 命令行运行

在项目根目录打开终端：

```bash
javac --release 8 -encoding UTF-8 -d classes src/SnakeGame.java
java -cp classes SnakeGame
```

## 操作说明

| 操作 | 按键 |
|---|---|
| 向上移动 | `↑` |
| 向下移动 | `↓` |
| 向左移动 | `←` |
| 向右移动 | `→` |
| 暂停 / 继续 | 游戏中按空格 |
| 重新开始 | 游戏结束后按空格 |

## 主要技术点

- 类与对象
- 继承 `JPanel`，实现事件监听接口
- `LinkedList` 保存蛇身坐标
- `Timer` 定时器控制游戏移动
- 键盘事件监听
- `Graphics` 图形绘制

## 优化记录

在初版基础上做的最小改动，未改动整体结构（`SnakeGame` + `GamePanel` 两个类）：

| 编号 | 问题 / 需求 | 改动 |
|---|---|---|
| 1 | `javac` 21 编译出的 class 无法被系统 Java 8 运行，双击 bat 直接报 `UnsupportedClassVersionError` | 编译命令加 `--release 8`，生成 Java 8 可用的字节码 |
| 2 | 原 bat 只在 `classes/SnakeGame.class` 不存在时编译，改完源码运行还是旧版本；编译失败也会继续启动 | 改为每次启动都重新编译，并加 `errorlevel` 检查 |
| 3 | 同一个定时器间隔内连按两次方向键可绕过防 180° 掉头判定，蛇头直接撞上第二节 | 加 `directionChanged` 标记，一帧只接受一次转向，`moveSnake()` 每帧重置 |
| 4 | 初版无暂停功能，窗口打开后也可能没拿到键盘焦点 | 空格暂停/继续 + 画面提示；构造时 `requestFocusInWindow()` |
| 5 | 编译产物 `.class` 被误提交进仓库 | `.gitignore` 忽略 `classes/`，从版本库移除已提交的 class |

验证方式：JDK 21 的 `javac --release 8` 编译通过，分别用 Java 8 与 JDK 21 的 `java -cp classes SnakeGame` 启动，窗口正常显示；`classes/SnakeGame.class` 的 class 文件版本为 52（Java 8）。
