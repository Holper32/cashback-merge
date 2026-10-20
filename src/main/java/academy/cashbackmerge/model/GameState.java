package academy.cashbackmerge.model;

public class GameState {
    private Board board;
    private int movesLeft;
    private int score;

    public GameState(Board board, int movesLeft) {
        this.board = board;
        this.movesLeft = movesLeft;
        this.score = 0;
    }

    public Board getBoard() {
        return board;
    }

    public void setBoard(Board board) {
        this.board = board;
    }

    public void decrementMoves() {
        if (movesLeft > 0) {
            movesLeft--;
        }
    }

    public void addScore(int point) {
        this.score += point;
    }

    public boolean isGameOver() {
        return movesLeft <= 0;
    }

    public int getScore() {
        return score;
    }

    public int getMovesLeft() {
        return movesLeft;
    }
}
