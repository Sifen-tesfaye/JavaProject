#!/bin/bash
cd "$(dirname "$0")"
echo "Compiling Royal Poker..."
mkdir -p out
javac -d out src/Card.java src/Deck.java src/HandEvaluator.java src/CardPanel.java src/TablePanel.java src/RulesPanel.java src/PokerGame.java
if [ $? -ne 0 ]; then
  echo ""
  echo "Compilation failed. Make sure Java JDK is installed."
  exit 1
fi
echo "Done! Launching game..."
java -cp out PokerGame
