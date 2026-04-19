const Game = require('./game/game');
const Bubble = require('./game/bubble');
const Word = require('./game/word');

const game = new Game();
const bubble = new Bubble();
const word = new Word();

// Automatically enter a word
const predefinedWord = "example"; // Replace with any word you want to use
word.setCurrentWord(predefinedWord);

// Start the game
game.start();

// Execute bubble and word logic
bubble.createBubbles();
word.checkUserInput();