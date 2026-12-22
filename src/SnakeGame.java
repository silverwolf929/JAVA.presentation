import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.*;
import java.util.LinkedList;
import java.util.Random;

/**
 * Java 贪吃蛇期末大作业（基础版 + 难度选择 + 暂停 + 最高分记录）
 *
 * 功能说明：
 * 1. 启动后先显示开始菜单，按 1 / 2 / 3 选择难度；
 * 2. 三个难度只改变蛇的移动速度，地图、规则和计分方式完全相同；
 * 3. 方向键控制小蛇上下左右移动；
 * 4. 吃到红色食物后身体变长、分数增加；
 * 5. 游戏中按 P 键暂停 / 继续；
 * 6. 撞到墙壁或撞到自己身体，游戏结束；
 * 7. 最高分保存到本地文件，关闭程序后再次打开仍然保留；
 * 8. 游戏结束后按空格返回菜单，按 1 / 2 / 3 直接开始对应难度。
 */
public class SnakeGame extends JFrame {

    public SnakeGame() {
        setTitle("Java 贪吃蛇");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        GamePanel panel = new GamePanel();
        add(panel);

        // 窗口大小根据面板推荐尺寸自动调整
        pack();
        setLocationRelativeTo(null); // 窗口居中显示
        setVisible(true);
    }

    public static void main(String[] args) {
        // Swing 界面建议在事件调度线程中创建
        SwingUtilities.invokeLater(() -> new SnakeGame());
    }
}

/**
 * 游戏面板：菜单、游戏逻辑、画面绘制、键盘监听都写在这里。
 */
class GamePanel extends JPanel implements ActionListener, KeyListener {

    // 格子大小（像素）
    private static final int CELL_SIZE = 20;
    // 横向格子数量
    private static final int COLUMNS = 30;
    // 纵向格子数量
    private static final int ROWS = 20;

    // 面板实际像素尺寸
    private static final int PANEL_WIDTH = COLUMNS * CELL_SIZE;
    private static final int PANEL_HEIGHT = ROWS * CELL_SIZE;

    // 方向常量
    private static final int UP = 0;
    private static final int DOWN = 1;
    private static final int LEFT = 2;
    private static final int RIGHT = 3;

    // 游戏状态常量
    private static final int STATE_MENU = 0;
    private static final int STATE_RUNNING = 1;
    private static final int STATE_PAUSED = 2;
    private static final int STATE_GAME_OVER = 3;

    // 难度移动间隔（毫秒）：数值越小，蛇移动越快
    private static final int SPEED_LEVEL_1 = 180; // 一级：最慢
    private static final int SPEED_LEVEL_2 = 130; // 二级：普通
    private static final int SPEED_LEVEL_3 = 80;  // 三级：最快

    // 最高分保存文件
    private static final String SCORE_FILE = "highscore.txt";

    // 蛇身：每个元素表示一个格子坐标
    private LinkedList<Point> snake;
    // 食物位置
    private Point food;
    // 当前移动方向
    private int direction;
    // 下一次要使用的方向（防止同一帧内按键导致反向自杀）
    private int nextDirection;
    // 当前分数
    private int score;
    // 最高分记录
    private int highScore;
    // 当前游戏状态
    private int state;
    // 当前难度：1、2、3
    private int level;
    // 定时器：每隔一段时间让蛇移动一步
    private Timer timer;
    // 随机数：用来生成食物位置
    private Random random;

    public GamePanel() {
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        random = new Random();
        highScore = loadHighScore();
        state = STATE_MENU;

        timer = new Timer(SPEED_LEVEL_2, this);
        timer.start();
    }

    /**
     * 读取本地最高分。
     */
    private int loadHighScore() {
        File file = new File(SCORE_FILE);
        if (!file.exists()) {
            return 0;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            if (line != null) {
                return Integer.parseInt(line.trim());
            }
        } catch (IOException | NumberFormatException e) {
            // 文件损坏或读取失败时，按 0 分处理
            return 0;
        }
        return 0;
    }

    /**
     * 把最高分保存到本地文件。
     */
    private void saveHighScore() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(SCORE_FILE))) {
            writer.write(String.valueOf(highScore));
        } catch (IOException e) {
            System.out.println("最高分保存失败：" + e.getMessage());
        }
    }

    /**
     * 初始化并开始指定难度的游戏。
     *
     * @param level 难度等级：1、2、3
     */
    private void startGame(int level) {
        this.level = level;
        snake = new LinkedList<>();
        direction = RIGHT;
        nextDirection = RIGHT;
        score = 0;
        state = STATE_RUNNING;

        // 难度区别只体现在定时器间隔，也就是蛇的移动速度上
        int speed;
        if (level == 1) {
            speed = SPEED_LEVEL_1;
        } else if (level == 3) {
            speed = SPEED_LEVEL_3;
        } else {
            speed = SPEED_LEVEL_2;
        }
        timer.setDelay(speed);

        // 初始蛇身长度为 3，蛇头在中间位置
        int startX = 5;
        int startY = ROWS / 2;
        snake.add(new Point(startX, startY));       // 蛇头
        snake.add(new Point(startX - 1, startY));  // 身体
        snake.add(new Point(startX - 2, startY));  // 尾巴

        spawnFood();
    }

    /**
     * 随机生成一个食物，且不与蛇身重合。
     */
    private void spawnFood() {
        boolean valid = false;
        while (!valid) {
            int x = random.nextInt(COLUMNS);
            int y = random.nextInt(ROWS);
            food = new Point(x, y);

            valid = true;
            for (Point p : snake) {
                if (p.equals(food)) {
                    valid = false;
                    break;
                }
            }
        }
    }

    /**
     * 定时器触发：游戏每走一步调用一次。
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
     */
    private void moveSnake() {
        direction = nextDirection;
        Point head = snake.getFirst();
        Point newHead = new Point(head);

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

        // 把新蛇头加到链表最前面
        snake.addFirst(newHead);

        // 判断是否吃到食物
        if (newHead.equals(food)) {
            score += 10;
            // 刷新最高分并保存到文件
            if (score > highScore) {
                highScore = score;
                saveHighScore();
            }
            spawnFood();
            // 吃到食物时不删除尾巴，身体变长
        } else {
            // 没吃到食物时删除尾巴，保持长度不变
            snake.removeLast();
        }
    }

    /**
     * 检查是否撞墙或撞到自己。
     */
    private void checkCollision() {
        Point head = snake.getFirst();

        // 撞墙判断
        if (head.x < 0 || head.x >= COLUMNS || head.y < 0 || head.y >= ROWS) {
            state = STATE_GAME_OVER;
            return;
        }

        // 撞到自己判断：蛇头和后面任意一节重合
        for (int i = 1; i < snake.size(); i++) {
            if (head.equals(snake.get(i))) {
                state = STATE_GAME_OVER;
                return;
            }
        }
    }

    /**
     * 绘制游戏画面。
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(Color.BLACK);
        g.fillRect(0, 0, PANEL_WIDTH, PANEL_HEIGHT);

        if (state == STATE_MENU) {
            drawMenu(g);
            return;
        }

        // 画浅灰色网格线
        g.setColor(new Color(40, 40, 40));
        for (int x = 0; x <= COLUMNS; x++) {
            g.drawLine(x * CELL_SIZE, 0, x * CELL_SIZE, PANEL_HEIGHT);
        }
        for (int y = 0; y <= ROWS; y++) {
            g.drawLine(0, y * CELL_SIZE, PANEL_WIDTH, y * CELL_SIZE);
        }

        // 画食物
        g.setColor(Color.RED);
        g.fillRect(food.x * CELL_SIZE + 2, food.y * CELL_SIZE + 2,
                CELL_SIZE - 4, CELL_SIZE - 4);

        // 画蛇：蛇头绿色，身体浅绿色
        for (int i = 0; i < snake.size(); i++) {
            Point p = snake.get(i);
            if (i == 0) {
                g.setColor(Color.GREEN);
            } else {
                g.setColor(new Color(100, 200, 100));
            }
            g.fillRect(p.x * CELL_SIZE + 1, p.y * CELL_SIZE + 1,
                    CELL_SIZE - 2, CELL_SIZE - 2);
        }

        // 画分数、难度和最高分
        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.BOLD, 16));
        g.drawString("分数：" + score, 10, 22);
        g.drawString("难度：" + level + " 级", 10, 44);
        g.drawString("最高分：" + highScore, 10, 66);

        // 暂停提示
        if (state == STATE_PAUSED) {
            g.setColor(Color.YELLOW);
            g.setFont(new Font("微软雅黑", Font.BOLD, 28));
            drawCenteredString(g, "游戏已暂停", PANEL_HEIGHT / 2 - 10);

            g.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            g.setColor(Color.WHITE);
            drawCenteredString(g, "按 P 键继续游戏", PANEL_HEIGHT / 2 + 25);
        }

        // 游戏结束提示
        if (state == STATE_GAME_OVER) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("微软雅黑", Font.BOLD, 28));
            String message = "游戏结束！得分：" + score;
            drawCenteredString(g, message, PANEL_HEIGHT / 2 - 10);

            g.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            String restart = "按空格返回菜单，按 1 / 2 / 3 重新开始";
            drawCenteredString(g, restart, PANEL_HEIGHT / 2 + 25);
        }
    }

    /**
     * 绘制开始菜单和难度选择界面。
     */
    private void drawMenu(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.BOLD, 32));
        drawCenteredString(g, "Java 贪吃蛇", PANEL_HEIGHT / 2 - 80);

        g.setFont(new Font("微软雅黑", Font.PLAIN, 20));
        g.drawString("按 1 开始：一级（速度较慢）", PANEL_WIDTH / 2 - 145, PANEL_HEIGHT / 2 - 20);
        g.drawString("按 2 开始：二级（普通速度）", PANEL_WIDTH / 2 - 145, PANEL_HEIGHT / 2 + 15);
        g.drawString("按 3 开始：三级（速度较快）", PANEL_WIDTH / 2 - 145, PANEL_HEIGHT / 2 + 50);

        g.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        drawCenteredString(g, "最高分：" + highScore, PANEL_HEIGHT / 2 + 95);
    }

    /**
     * 让一行文字水平居中。
     */
    private void drawCenteredString(Graphics g, String text, int y) {
        FontMetrics metrics = g.getFontMetrics();
        int x = (PANEL_WIDTH - metrics.stringWidth(text)) / 2;
        g.drawString(text, x, y);
    }

    /**
     * 键盘按下监听：菜单选难度、游戏中暂停和控制方向、结束后重开。
     */
    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        // 菜单状态：按 1 / 2 / 3 选择难度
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

        // 游戏结束状态：空格返回菜单；1 / 2 / 3 直接开始对应难度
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

        // 暂停 / 继续：P 键在游戏中和暂停状态之间切换
        if (key == KeyEvent.VK_P) {
            if (state == STATE_RUNNING) {
                state = STATE_PAUSED;
            } else if (state == STATE_PAUSED) {
                state = STATE_RUNNING;
            }
            repaint();
            return;
        }

        // 暂停时不允许控制方向
        if (state != STATE_RUNNING) {
            return;
        }

        // 方向控制：禁止直接 180 度掉头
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

    @Override
    public void keyReleased(KeyEvent e) {
        // 本游戏不需要处理按键松开
    }

    @Override
    public void keyTyped(KeyEvent e) {
        // 本游戏不需要处理字符输入
    }
}
