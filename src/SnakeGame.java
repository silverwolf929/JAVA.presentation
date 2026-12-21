import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.LinkedList;
import java.util.Random;

/**
 * Java 贪吃蛇期末大作业（Swing 基础版）
 *
 * 功能说明：
 * 1. 方向键控制小蛇上下左右移动；
 * 2. 吃到红色食物后身体变长、分数增加；
 * 3. 撞到墙壁或撞到自己身体，游戏结束；
 * 4. 游戏中按空格暂停/继续，游戏结束后按空格重新开始；
 * 5. 界面上实时显示当前分数。
 *
 * 代码结构：
 * SnakeGame        主窗口和游戏整体控制
 * GamePanel        负责绘制游戏画面、处理按键和定时移动
 * Point / 坐标     用链表保存蛇身每一节的位置
 */
public class SnakeGame extends JFrame {

    public SnakeGame() {
        setTitle("Java 贪吃蛇");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        GamePanel panel = new GamePanel();
        add(panel);
        panel.requestFocusInWindow(); // 确保打开窗口后按键立即生效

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
 * 游戏面板：游戏逻辑、画面绘制、键盘监听都写在这里。
 */
class GamePanel extends JPanel implements ActionListener, KeyListener {

    // 格子大小（像素）
    private static final int CELL_SIZE = 20;
    // 横向格子数量
    private static final int COLUMNS = 30;
    // 纵向格子数量
    private static final int ROWS = 20;
    // 定时器间隔（毫秒），数值越小蛇越快
    private static final int TICK_INTERVAL = 150;

    // 面板实际像素尺寸
    private static final int PANEL_WIDTH = COLUMNS * CELL_SIZE;
    private static final int PANEL_HEIGHT = ROWS * CELL_SIZE;

    // 方向常量
    private static final int UP = 0;
    private static final int DOWN = 1;
    private static final int LEFT = 2;
    private static final int RIGHT = 3;

    // 蛇身：每个元素表示一个格子坐标
    private LinkedList<Point> snake;
    // 食物位置
    private Point food;
    // 当前移动方向
    private int direction;
    // 下一次要使用的方向（防止同一帧内按键导致反向自杀）
    private int nextDirection;
    // 本帧是否已经改过方向（一帧只接受一次转向）
    private boolean directionChanged;
    // 当前分数
    private int score;
    // 是否游戏结束
    private boolean gameOver;
    // 是否暂停
    private boolean paused;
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
        initGame();

        timer = new Timer(TICK_INTERVAL, this);
        timer.start();
    }

    /**
     * 初始化游戏数据：蛇放在中间偏左，食物随机出现。
     */
    private void initGame() {
        snake = new LinkedList<>();
        direction = RIGHT;
        nextDirection = RIGHT;
        directionChanged = false;
        score = 0;
        gameOver = false;
        paused = false;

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
        if (!gameOver && !paused) {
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
        directionChanged = false; // 新的一帧允许重新转向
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
            gameOver = true;
            return;
        }

        // 撞到自己判断：蛇头和后面任意一节重合
        for (int i = 1; i < snake.size(); i++) {
            if (head.equals(snake.get(i))) {
                gameOver = true;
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

        // 画分数
        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.BOLD, 16));
        g.drawString("分数：" + score, 10, 22);

        // 暂停提示
        if (paused && !gameOver) {
            g.setFont(new Font("微软雅黑", Font.BOLD, 28));
            String pauseTip = "已暂停（按空格继续）";
            int pauseWidth = g.getFontMetrics().stringWidth(pauseTip);
            g.drawString(pauseTip, (PANEL_WIDTH - pauseWidth) / 2, PANEL_HEIGHT / 2);
        }

        // 游戏结束提示
        if (gameOver) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("微软雅黑", Font.BOLD, 28));
            String message = "游戏结束！得分：" + score;
            int messageWidth = g.getFontMetrics().stringWidth(message);
            g.drawString(message, (PANEL_WIDTH - messageWidth) / 2, PANEL_HEIGHT / 2 - 10);

            g.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            String restart = "按空格键重新开始";
            int restartWidth = g.getFontMetrics().stringWidth(restart);
            g.drawString(restart, (PANEL_WIDTH - restartWidth) / 2, PANEL_HEIGHT / 2 + 25);
        }
    }

    /**
     * 键盘按下监听：控制方向、暂停和重新开始。
     */
    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (gameOver) {
            // 游戏结束后按空格重新开始
            if (key == KeyEvent.VK_SPACE) {
                initGame();
                repaint();
                timer.restart();
            }
            return;
        }

        // 游戏中按空格暂停 / 继续
        if (key == KeyEvent.VK_SPACE) {
            paused = !paused;
            repaint();
            return;
        }

        // 一帧内只接受一次转向，避免连按两个方向导致 180 度掉头
        if (directionChanged) {
            return;
        }

        // 方向控制：禁止直接 180 度掉头
        switch (key) {
            case KeyEvent.VK_UP:
                if (direction != DOWN) {
                    nextDirection = UP;
                    directionChanged = true;
                }
                break;
            case KeyEvent.VK_DOWN:
                if (direction != UP) {
                    nextDirection = DOWN;
                    directionChanged = true;
                }
                break;
            case KeyEvent.VK_LEFT:
                if (direction != RIGHT) {
                    nextDirection = LEFT;
                    directionChanged = true;
                }
                break;
            case KeyEvent.VK_RIGHT:
                if (direction != LEFT) {
                    nextDirection = RIGHT;
                    directionChanged = true;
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
