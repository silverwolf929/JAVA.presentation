@echo off
chcp 65001 >nul
cd /d %~dp0

if not exist classes\SnakeGame.class (
    echo 正在编译游戏...
    javac -encoding UTF-8 -d classes src\SnakeGame.java
)

echo 启动贪吃蛇游戏...
java -cp classes SnakeGame
pause
