class Game {
    constructor() {
        this.isRunning = false;
        this.bubble = new Bubble();
        this.word = new Word();
        this.autoWord = this.generateAutoWord();
    }

    generateAutoWord() {
        // Logic to generate a random word
        const words = ['example', 'game', 'bubble', 'word', 'javascript'];
        return words[Math.floor(Math.random() * words.length)];
    }

    start() {
        this.isRunning = true;
        console.log(`Game started with auto-generated word: ${this.autoWord}`);
        this.bubbleLogic();
        this.wordLogic();
    }

    stop() {
        this.isRunning = false;
        console.log('Game stopped');
    }

    bubbleLogic() {
        // Logic for bubble mechanics
        console.log('Executing bubble logic...');
        this.bubble.create();
    }

    wordLogic() {
        // Logic for word mechanics
        console.log('Executing word logic...');
        this.word.checkInput(this.autoWord);
    }
}

export default Game;