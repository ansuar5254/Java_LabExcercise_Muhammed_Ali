@echo off
echo === Texas Hold'em Poker ===

if not exist out mkdir out

javac -d out src\Main.java src\gui\PokerTablePanel.java

if %errorlevel% neq 0 (
    echo BUILD FAILED. Install Java JDK 17+ from https://adoptium.net
    pause
    exit /b 1
)

echo Build OK. Starting game...
java -cp out Main
pause