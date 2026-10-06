package academy.cashbackmerge;

import java.util.ArrayList;
import java.util.List;

public class Board {

    public record Position(int row, int col) {}
    ;

    public static final int SIZE = 4;
    private final Tile[][] grid;

    public Board() {
        this.grid = new Tile[SIZE][SIZE];
    }

    public Board(Board other) {
        this.grid = new Tile[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                this.grid[r][c] = other.grid[r][c];
            }
        }
    }

    private void checkBounds(int row, int col) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
            throw new IndexOutOfBoundsException("плитка выходит за пределы поля 4x4");
        }
    }

    public Tile getTile(int row, int col) {
        checkBounds(row, col);
        return grid[row][col];
    }

    public void setTile(int row, int col, Tile tile) {
        checkBounds(row, col);
        grid[row][col] = tile;
    }

    public boolean isEmpty(int row, int col) {
        return getTile(row, col) == null;
    }

    public List<Position> getEmptyPositions() {
        List<Position> empty = new ArrayList<>();
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (grid[r][c] == null) {
                    empty.add(new Position(r, c));
                }
            }
        }
        return empty;
    }
}
