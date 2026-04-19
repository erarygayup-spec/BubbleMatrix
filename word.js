class Word {
    constructor() {
        this.words = ["apple", "banana", "cherry", "date", "elderberry"];
        this.currentWord = this.generateWord();
    }

    generateWord() {
        const randomIndex = Math.floor(Math.random() * this.words.length);
        return this.words[randomIndex];
    }

    checkInput(userInput) {
        return userInput === this.currentWord;
    }

    updateGameState() {
        // Logic to update the game state based on word interactions
    }
}

export default Word;