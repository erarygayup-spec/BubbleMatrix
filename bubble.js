class Bubble {
    constructor() {
        this.bubbles = [];
        this.word = this.generateWord();
    }

    generateWord() {
        const words = ["example", "bubble", "game", "javascript", "coding"];
        return words[Math.floor(Math.random() * words.length)];
    }

    createBubble() {
        const bubble = {
            word: this.word,
            // Additional properties for the bubble can be added here
        };
        this.bubbles.push(bubble);
    }

    updateBubbles() {
        // Logic to update bubble positions or states
    }

    renderBubbles(context) {
        this.bubbles.forEach(bubble => {
            // Logic to render each bubble on the canvas
        });
    }
}

export default Bubble;