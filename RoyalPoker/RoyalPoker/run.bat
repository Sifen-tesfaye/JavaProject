@echo off
cd /d "%~dp0"
echo Compiling Royal Poker...
if not exist out mkdir out
javac -d out src\Card.java src\Deck.java src\HandEvaluator.java src\CardPanel.java src\TablePanel.java src\RulesPanel.java src\PokerGame.java
if %errorlevel% neq 0 (
    echo.
    echo Compilation failed. Make sure Java JDK is installed.
    pause
    exit /b 1
)
echo Done! Launching game...
java -cp out PokerGame
pause
