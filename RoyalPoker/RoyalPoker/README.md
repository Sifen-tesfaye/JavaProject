# Royal Poker — Java Edition

A beautiful Texas Hold'em poker game built with Java Swing.
Shiny red & white theme, gold accents, green felt table, animated cards, and a full rules panel.

## Requirements
- Java JDK 8 or higher (https://adoptium.net)

## How to Run

### Windows
Double-click `run.bat`  
or open Command Prompt here and type:
    run.bat

### Mac / Linux
Open Terminal in this folder and run:
    chmod +x run.sh
    ./run.sh

## Project Structure

    RoyalPoker/
    ├── src/
    │   ├── Card.java           — Card model (rank, suit, red/black)
    │   ├── Deck.java           — Shuffled 52-card deck
    │   ├── HandEvaluator.java  — Poker hand ranking (High Card → Royal Flush)
    │   ├── CardPanel.java      — Beautiful painted card widget
    │   ├── TablePanel.java     — Green felt table with gold border
    │   ├── RulesPanel.java     — Side panel: hand rankings + how to play
    │   └── PokerGame.java      — Main window, game logic, all UI
    ├── out/                    — Compiled .class files (auto-created)
    ├── run.bat                 — Windows launcher
    ├── run.sh                  — Mac/Linux launcher
    └── README.md

## Gameplay
1. Press **Deal Hand** — you and the opponent each get 2 hole cards ($20 ante)
2. Choose **Call**, **Check**, **Raise** (use slider), or **Fold**
3. **Flop** → **Turn** → **River** — community cards revealed each round
4. **Showdown** — best 5-card hand wins the pot
5. Winner cards glow gold; a popup shows the result
