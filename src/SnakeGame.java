// Swing 基础组件：窗口、面板、定时器、字体等
import javax.swing.*;
// AWT 绘图与事件相关类：颜色、坐标、绘图上下文、按键事件等
import java.awt.*;
// 定时器触发的动作事件
import java.awt.event.ActionEvent;
// 动作事件监听器接口
import java.awt.event.ActionListener;
// 键盘事件对象
import java.awt.event.KeyEvent;
// 键盘事件监听器接口
import java.awt.event.KeyListener;
// 文件读写相关类：File、Reader、Writer、IOException 等
import java.io.*;
// 用链表保存蛇身每一节坐标
import java.util.LinkedList;
// 随机数生成食物位置
import java.util.Random;

/**
 * Java 贪吃蛇期末大作业（基础版 + 难度选择 + 暂停 + 最高分 + 食物统计）
 *
 * 一、项目概述
 * 本项目使用 Java Swing 实现一个桌面版贪吃蛇小游戏。程序启动后先进入难度菜单，
 * 玩家选择一级、二级或三级难度后开始游戏。蛇通过方向键控制移动，吃到红色食物后
 * 身体变长、分数增加，并统计本局吃到食物的数量。游戏过程中可以按 P 键暂停或继续；
 * 撞到墙壁或撞到自己身体后游戏结束。最高分通过本地文件保存，关闭程序后不会丢失。
 *
 * 二、整体结构
 * 1. SnakeGame：主窗口类，继承 JFrame，负责创建窗口并挂载游戏面板。
 * 2. GamePanel：游戏面板类，继承 JPanel，实现 ActionListener 和 KeyListener，
 *    负责游戏数据、定时移动、碰撞检测、画面绘制、键盘输入和最高分读写。
 *
 * 三、游戏状态流转
 * STATE_MENU（菜单）
 *      │ 玩家按 1 / 2 / 3 选择难度
 *      ▼
 * STATE_RUNNING（游戏进行中）
 *      │ 按 P 键
 *      ▼
 * STATE_PAUSED（暂停）
 *      │ 再按 P 键
 *      ▼
 * STATE_RUNNING（继续游戏）
 *      │ 撞墙或撞到自己
 *      ▼
 * STATE_GAME_OVER（游戏结束）
 *      │ 按空格返回菜单
 *      ▼
 * STATE_MENU（菜单）
 *
 * 四、功能说明
 * 1. 启动后先显示开始菜单，按 1 / 2 / 3 选择难度；
 * 2. 三个难度只改变蛇的移动速度，地图、规则和计分方式完全相同；
 * 3. 方向键控制小蛇上下左右移动；
 * 4. 吃到红色食物后身体变长、分数增加；
 * 5. 游戏中按 P 键暂停 / 继续；
 * 6. 统计本局吃到食物的数量；
 * 7. 撞到墙壁或撞到自己身体，游戏结束；
 * 8. 最高分保存到本地文件，关闭程序后再次打开仍然保留；
 * 9. 游戏结束后按空格返回菜单，按 1 / 2 / 3 直接开始对应难度。
 */
public class SnakeGame extends JFrame {

    /**
     * 主窗口构造方法。
     * 作用：设置窗口标题、关闭行为、禁止缩放，创建游戏面板并放入窗口，最后让窗口居中显示。
     */
    public SnakeGame() {
        setTitle("Java 贪吃蛇");
        // 点击窗口关闭按钮时退出整个程序
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // 禁止用户手动调整窗口大小，避免画面比例错乱
        setResizable(false);

        // 创建游戏面板，所有游戏逻辑和绘制都在 GamePanel 中完成
        GamePanel panel = new GamePanel();
        add(panel);

        // 根据面板推荐尺寸自动调整窗口大小
        pack();
        // 窗口在屏幕居中显示，参数 null 表示相对于屏幕居中
        setLocationRelativeTo(null);
        // 显示窗口
        setVisible(true);
    }

    /**
     * 程序入口 main 方法。
     * 作用：Java Swing 界面建议在事件调度线程中创建，避免界面线程和业务线程混在一起。
     *
     * @param args 命令行参数，本游戏不使用
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SnakeGame());
    }
}

/**
 * 游戏面板类。
 *
 * 实现的接口：
 * - ActionListener：接收定时器事件，每隔固定时间让蛇移动一步。
 * - KeyListener：接收键盘事件，处理方向控制、暂停和菜单选择。
 *
 * 关键职责：
 * 1. 保存蛇身、食物、分数、食物数量、最高分、难度和当前状态；
 * 2. 控制蛇的移动、生长和碰撞检测；
 * 3. 使用 Graphics 绘制网格、食物、蛇、提示文字和菜单；
 * 4. 读写本地最高分文件。
 */
class GamePanel extends JPanel implements ActionListener, KeyListener {

    // ========== 常量配置 ==========

    // 每个格子的边长（像素），蛇身和食物都按格子大小绘制
    private static final int CELL_SIZE = 20;
    // 地图横向格子数量
    private static final int COLUMNS = 30;
    // 地图纵向格子数量
    private static final int ROWS = 20;

    // 面板实际像素宽度 = 横向格子数 × 格子大小
    private static final int PANEL_WIDTH = COLUMNS * CELL_SIZE;
    // 面板实际像素高度 = 纵向格子数 × 格子大小
    private static final int PANEL_HEIGHT = ROWS * CELL_SIZE;

    // 向上方向常量，避免在代码中直接写魔法数字
    private static final int UP = 0;
    // 向下方向常量
    private static final int DOWN = 1;
    // 向左方向常量
    private static final int LEFT = 2;
    // 向右方向常量
    private static final int RIGHT = 3;

    // 菜单状态：显示开始菜单和难度选项
    private static final int STATE_MENU = 0;
    // 游戏进行中：蛇可以正常移动和响应方向键
    private static final int STATE_RUNNING = 1;
    // 暂停状态：蛇不移动，方向键不生效
    private static final int STATE_PAUSED = 2;
    // 游戏结束状态：显示本局得分、食物数量和重开提示
    private static final int STATE_GAME_OVER = 3;

    // 一级难度移动间隔（毫秒）：数值越大蛇越慢
    private static final int SPEED_LEVEL_1 = 180;
    // 二级难度移动间隔（毫秒）
    private static final int SPEED_LEVEL_2 = 130;
    // 三级难度移动间隔（毫秒）：数值越小蛇越快
    private static final int SPEED_LEVEL_3 = 80;

    // 最高分保存文件名；该文件属于本地运行记录，已在 .gitignore 中忽略
    private static final String SCORE_FILE = "highscore.txt";

    // ========== 游戏数据变量 ==========

    /**
     * 蛇身链表。
     * 链表第一个元素是蛇头，最后一个元素是蛇尾。
     * 每个 Point 保存一个格子坐标，x 表示列号，y 表示行号。
     */
    private LinkedList<Point> snake;

    /**
     * 当前食物所在格子坐标。
     */
    private Point food;

    /**
     * 当前蛇实际移动方向。
     * 取值为 UP / DOWN / LEFT / RIGHT。
     */
    private int direction;

    /**
     * 下一次移动将要使用的方向。
     * 先用 nextDirection 保存玩家本次按键意图，等下一移动周期再更新到 direction，
     * 避免同一帧内连续按键导致蛇直接 180 度掉头。
     */
    private int nextDirection;

    /**
     * 本局当前分数。每吃到一个食物加 10 分。
     */
    private int score;

    /**
     * 本局吃到食物的数量。每吃到一个食物加 1，新一局开始时重置为 0。
     */
    private int foodCount;

    /**
     * 历史最高分。从本地文件读取，破纪录后立即写回文件。
     */
    private int highScore;

    /**
     * 当前游戏状态。取值为 STATE_MENU / STATE_RUNNING / STATE_PAUSED / STATE_GAME_OVER。
     */
    private int state;

    /**
     * 当前难度等级：1 表示一级，2 表示二级，3 表示三级。
     */
    private int level;

    /**
     * Swing 定时器。
     * 每隔 delay 毫秒触发一次 ActionListener，让蛇移动一步。
     */
    private Timer timer;

    /**
     * 随机数生成器。用于随机生成食物坐标。
     */
    private Random random;

    /**
     * 游戏面板构造方法。
     * 作用：设置面板尺寸、背景色、键盘焦点，初始化随机数、最高分和菜单状态，创建并启动定时器。
     */
    public GamePanel() {
        // 设置面板推荐大小，主窗口 pack() 会根据该尺寸调整
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setBackground(Color.BLACK);
        // 面板需要获得键盘焦点，否则无法接收 KeyEvent
        setFocusable(true);
        addKeyListener(this);

        random = new Random();
        // 启动时先读取本地最高分；如果文件不存在则按 0 分处理
        highScore = loadHighScore();
        // 程序刚启动时处于菜单状态
        state = STATE_MENU;

        // 定时器初始使用二级速度；真正开始游戏时会根据难度重新设置间隔
        timer = new Timer(SPEED_LEVEL_2, this);
        timer.start();
    }

    /**
     * 读取本地最高分文件。
     * 作用：程序启动时把历史最高分读入内存。
     * 返回值：文件中保存的最高分；文件不存在、损坏或格式错误时返回 0。
     */
    private int loadHighScore() {
        // 根据文件名创建 File 对象，用于判断文件是否存在
        File file = new File(SCORE_FILE);
        // 首次运行时文件可能不存在，此时最高分默认为 0
        if (!file.exists()) {
            return 0;
        }

        // try-with-resources 会自动关闭 BufferedReader，避免资源泄漏
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            // 读取文件第一行；最高分文件只保存一个数字
            String line = reader.readLine();
            if (line != null) {
                // trim 去除前后空格，再转换为整数
                return Integer.parseInt(line.trim());
            }
        } catch (IOException | NumberFormatException e) {
            // 文件读取失败或数字格式错误时，不影响游戏继续运行
            return 0;
        }
        // 文件存在但内容为空时，也按 0 分处理
        return 0;
    }

    /**
     * 把最高分写入本地文件。
     * 作用：当前分数破纪录后立即保存，程序关闭后最高分仍然保留。
     */
    private void saveHighScore() {
        // 覆盖写入最高分文件；String.valueOf 把整数转成字符串
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(SCORE_FILE))) {
            writer.write(String.valueOf(highScore));
        } catch (IOException e) {
            // 保存失败时只打印提示，不让游戏直接崩溃
            System.out.println("最高分保存失败：" + e.getMessage());
        }
    }

    /**
     * 开始新一局游戏。
     * 作用：清空上一局数据，初始化蛇身、方向、分数、食物数量和游戏状态，
     * 并根据所选难度设置定时器速度，最后生成第一个食物。
     *
     * @param level 难度等级：1、2、3
     */
    private void startGame(int level) {
        this.level = level;
        snake = new LinkedList<>();
        direction = RIGHT;
        nextDirection = RIGHT;
        score = 0;
        foodCount = 0;
        state = STATE_RUNNING;

        // 根据难度选择移动间隔。难度之间只改变速度，不改变地图和规则。
        int speed;
        if (level == 1) {
            speed = SPEED_LEVEL_1;
        } else if (level == 3) {
            speed = SPEED_LEVEL_3;
        } else {
            speed = SPEED_LEVEL_2;
        }
        timer.setDelay(speed);

        // 初始蛇身长度为 3：第一个元素是蛇头，后面依次是身体和尾巴
        int startX = 5;
        int startY = ROWS / 2;
        snake.add(new Point(startX, startY));       // 蛇头
        snake.add(new Point(startX - 1, startY));  // 身体
        snake.add(new Point(startX - 2, startY));  // 尾巴

        spawnFood();
    }

    /**
     * 随机生成食物坐标。
     * 作用：在地图范围内随机选择一个格子，循环判断该位置是否与蛇身重合；
     * 如果重合就重新随机，直到食物出现在空闲位置。
     */
    private void spawnFood() {
        // valid 表示当前随机位置是否可以放置食物
        boolean valid = false;
        while (!valid) {
            // nextInt(n) 生成 0 到 n-1 之间的随机整数，正好对应地图格子下标
            int x = random.nextInt(COLUMNS);
            int y = random.nextInt(ROWS);
            food = new Point(x, y);

            // 先假设位置合法，再逐节检查是否与蛇身重合
            valid = true;
            for (Point p : snake) {
                if (p.equals(food)) {
                    // 食物和蛇身重合，标记为不合法并结束检查
                    valid = false;
                    break;
                }
            }
        }
    }

    /**
     * 定时器事件回调方法。
     * 作用：每隔固定时间被 Timer 调用一次。只有游戏处于进行中状态时，
     * 才执行移动、碰撞检测和重绘；暂停、菜单、结束状态下蛇不移动。
     *
     * @param e 定时器触发的动作事件
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (state == STATE_RUNNING) {
            moveSnake();
            checkCollision();
            repaint();
        }
    }

    /**
     * 让蛇向前移动一步。
     * 作用：
     * 1. 根据当前方向计算新蛇头坐标；
     * 2. 把新蛇头加入链表最前面；
     * 3. 如果吃到食物：加分、食物数量加 1、刷新最高分、生成新食物，并且不删尾巴，蛇身变长；
     * 4. 如果没吃到食物：删除链表最后一个尾巴节点，蛇身长度保持不变。
     */
    private void moveSnake() {
        // 把本次按键保存的方向真正应用到当前方向
        direction = nextDirection;
        // 取出当前蛇头，作为新蛇头坐标的复制来源
        Point head = snake.getFirst();
        Point newHead = new Point(head);

        // 根据方向修改新蛇头坐标：y 减小向上，y 增大向下，x 减小向左，x 增大向右
        switch (direction) {
            case UP:
                newHead.y--;
                break;
            case DOWN:
                newHead.y++;
                break;
            case LEFT:
                newHead.x--;
                break;
            case RIGHT:
                newHead.x++;
                break;
        }

        // 新蛇头加入链表最前面，链表顺序始终为：蛇头 → 身体 → 尾巴
        snake.addFirst(newHead);

        // 判断新蛇头是否到达食物位置
        if (newHead.equals(food)) {
            // 每吃到一个食物加 10 分，并统计食物数量
            score += 10;
            foodCount++;

            // 如果本局分数超过历史最高分，更新最高分并保存到文件
            if (score > highScore) {
                highScore = score;
                saveHighScore();
            }

            // 重新生成下一个食物；不删除尾巴，所以蛇身变长
            spawnFood();
        } else {
            // 没吃到食物时删除尾巴，整体向前移动一步，蛇身长度不变
            snake.removeLast();
        }
    }

    /**
     * 碰撞检测方法。
     * 作用：检查蛇头是否撞到墙壁，或者是否撞到自己身体的某一节。
     * 如果发生碰撞，把游戏状态改为 STATE_GAME_OVER。
     */
    private void checkCollision() {
        Point head = snake.getFirst();

        // 撞墙判断：x 或 y 超出地图边界
        if (head.x < 0 || head.x >= COLUMNS || head.y < 0 || head.y >= ROWS) {
            state = STATE_GAME_OVER;
            return;
        }

        // 撞到自己判断：蛇头坐标与后面任意一节身体坐标重合
        // 从下标 1 开始，因为下标 0 是蛇头本身
        for (int i = 1; i < snake.size(); i++) {
            if (head.equals(snake.get(i))) {
                state = STATE_GAME_OVER;
                return;
            }
        }
    }

    /**
     * 面板绘制方法。
     * 作用：每次界面需要刷新时由 Swing 自动调用，根据当前状态绘制菜单、网格、食物、蛇、
     * 分数信息、暂停提示或游戏结束提示。
     *
     * @param g 绘图上下文，提供画线、画矩形、写文字等方法
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // 先用黑色铺满整个面板
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, PANEL_WIDTH, PANEL_HEIGHT);

        // 菜单状态只绘制菜单，不绘制游戏地图
        if (state == STATE_MENU) {
            drawMenu(g);
            return;
        }

        // 画浅灰色网格线，帮助玩家识别格子位置
        g.setColor(new Color(40, 40, 40));
        for (int x = 0; x <= COLUMNS; x++) {
            g.drawLine(x * CELL_SIZE, 0, x * CELL_SIZE, PANEL_HEIGHT);
        }
        for (int y = 0; y <= ROWS; y++) {
            g.drawLine(0, y * CELL_SIZE, PANEL_WIDTH, y * CELL_SIZE);
        }

        // 画红色食物，四周留 2 像素边距，看起来比格子小一点
        g.setColor(Color.RED);
        g.fillRect(food.x * CELL_SIZE + 2, food.y * CELL_SIZE + 2,
                CELL_SIZE - 4, CELL_SIZE - 4);

        // 画蛇：下标 0 为蛇头，使用绿色；其余身体部分使用浅绿色
        for (int i = 0; i < snake.size(); i++) {
            Point p = snake.get(i);
            if (i == 0) {
                g.setColor(Color.GREEN);
            } else {
                g.setColor(new Color(100, 200, 100));
            }
            // 每个格子四周留 1 像素边距，避免相邻蛇身贴在一起
            g.fillRect(p.x * CELL_SIZE + 1, p.y * CELL_SIZE + 1,
                    CELL_SIZE - 2, CELL_SIZE - 2);
        }

        // 左上角绘制分数、食物数量、难度和最高分
        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.BOLD, 16));
        g.drawString("分数：" + score, 10, 22);
        g.drawString("食物：" + foodCount + " 个", 10, 44);
        g.drawString("难度：" + level + " 级", 10, 66);
        g.drawString("最高分：" + highScore, 10, 88);

        // 暂停状态：在画面中央显示暂停提示
        if (state == STATE_PAUSED) {
            g.setColor(Color.YELLOW);
            g.setFont(new Font("微软雅黑", Font.BOLD, 28));
            drawCenteredString(g, "游戏已暂停", PANEL_HEIGHT / 2 - 10);

            g.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            g.setColor(Color.WHITE);
            drawCenteredString(g, "按 P 键继续游戏", PANEL_HEIGHT / 2 + 25);
        }

        // 游戏结束状态：显示本局得分、食物数量和重开提示
        if (state == STATE_GAME_OVER) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("微软雅黑", Font.BOLD, 28));
            String message = "游戏结束！得分：" + score;
            drawCenteredString(g, message, PANEL_HEIGHT / 2 - 25);

            g.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            String foodMessage = "吃到食物：" + foodCount + " 个";
            drawCenteredString(g, foodMessage, PANEL_HEIGHT / 2 + 5);

            String restart = "按空格返回菜单，按 1 / 2 / 3 重新开始";
            drawCenteredString(g, restart, PANEL_HEIGHT / 2 + 35);
        }
    }

    /**
     * 绘制开始菜单和难度选择界面。
     * 作用：在菜单状态下显示标题、三个难度选项和历史最高分。
     *
     * @param g 绘图上下文
     */
    private void drawMenu(Graphics g) {
        // 绘制标题，字号最大并加粗
        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.BOLD, 32));
        drawCenteredString(g, "Java 贪吃蛇", PANEL_HEIGHT / 2 - 80);

        // 绘制三个难度选项，纵向依次排列
        g.setFont(new Font("微软雅黑", Font.PLAIN, 20));
        g.drawString("按 1 开始：一级（速度较慢）", PANEL_WIDTH / 2 - 145, PANEL_HEIGHT / 2 - 20);
        g.drawString("按 2 开始：二级（普通速度）", PANEL_WIDTH / 2 - 145, PANEL_HEIGHT / 2 + 15);
        g.drawString("按 3 开始：三级（速度较快）", PANEL_WIDTH / 2 - 145, PANEL_HEIGHT / 2 + 50);

        // 菜单底部显示历史最高分
        g.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        drawCenteredString(g, "最高分：" + highScore, PANEL_HEIGHT / 2 + 95);
    }

    /**
     * 居中绘制一行文字的辅助方法。
     * 作用：根据文字宽度计算水平起始坐标，让文字在面板内水平居中。
     *
     * @param g    绘图上下文
     * @param text 要绘制的文字
     * @param y    文字所在的纵向位置
     */
    private void drawCenteredString(Graphics g, String text, int y) {
        // FontMetrics 用于获取当前字体下文字的宽度，方便计算水平居中位置
        FontMetrics metrics = g.getFontMetrics();
        int x = (PANEL_WIDTH - metrics.stringWidth(text)) / 2;
        g.drawString(text, x, y);
    }

    /**
     * 键盘按下事件回调方法。
     * 作用：根据当前游戏状态处理按键：
     * - 菜单状态：按 1 / 2 / 3 开始对应难度；
     * - 结束状态：按空格返回菜单，按 1 / 2 / 3 直接重开；
     * - 进行中或暂停：按 P 切换暂停 / 继续；
     * - 进行中：方向键控制移动方向，同时禁止直接反向掉头。
     *
     * @param e 键盘事件
     */
    @Override
    public void keyPressed(KeyEvent e) {
        // getKeyCode 返回按下按键的编码，例如方向键、数字键、空格键、P 键
        int key = e.getKeyCode();

        // 菜单状态：选择难度并进入游戏
        if (state == STATE_MENU) {
            if (key == KeyEvent.VK_1) {
                startGame(1);
            } else if (key == KeyEvent.VK_2) {
                startGame(2);
            } else if (key == KeyEvent.VK_3) {
                startGame(3);
            }
            repaint();
            return;
        }

        // 游戏结束状态：返回菜单或选择难度重开
        if (state == STATE_GAME_OVER) {
            if (key == KeyEvent.VK_SPACE) {
                state = STATE_MENU;
            } else if (key == KeyEvent.VK_1) {
                startGame(1);
            } else if (key == KeyEvent.VK_2) {
                startGame(2);
            } else if (key == KeyEvent.VK_3) {
                startGame(3);
            }
            repaint();
            return;
        }

        // P 键切换暂停和继续
        if (key == KeyEvent.VK_P) {
            if (state == STATE_RUNNING) {
                state = STATE_PAUSED;
            } else if (state == STATE_PAUSED) {
                state = STATE_RUNNING;
            }
            repaint();
            return;
        }

        // 暂停状态下不响应方向键
        if (state != STATE_RUNNING) {
            return;
        }

        // 方向控制：禁止直接 180 度掉头，例如向右移动时不能直接按左键
        switch (key) {
            case KeyEvent.VK_UP:
                if (direction != DOWN) {
                    nextDirection = UP;
                }
                break;
            case KeyEvent.VK_DOWN:
                if (direction != UP) {
                    nextDirection = DOWN;
                }
                break;
            case KeyEvent.VK_LEFT:
                if (direction != RIGHT) {
                    nextDirection = LEFT;
                }
                break;
            case KeyEvent.VK_RIGHT:
                if (direction != LEFT) {
                    nextDirection = RIGHT;
                }
                break;
        }
    }

    /**
     * 键盘松开事件回调方法。
     * 本游戏只需要按下事件，因此该方法不做处理。
     *
     * @param e 键盘事件
     */
    @Override
    public void keyReleased(KeyEvent e) {
        // 留空即可，接口要求必须实现
    }

    /**
     * 键盘字符输入事件回调方法。
     * 本游戏使用方向键和功能键，不处理字符输入，因此该方法不做处理。
     *
     * @param e 键盘事件
     */
    @Override
    public void keyTyped(KeyEvent e) {
        // 留空即可，接口要求必须实现
    }
}
