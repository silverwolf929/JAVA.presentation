@echo off
chcp 65001 >nul
cd /d %~dp0

echo 正在编译游戏...
javac --release 8 -Xlint:-options -encoding UTF-8 -d classes src\SnakeGame.java
if errorlevel 1 (
    echo 编译失败，请检查 JDK 是否安装。
    pause
    exit /b 1
)

echo 启动贪吃蛇游戏...
java -cp classes SnakeGame
pause
