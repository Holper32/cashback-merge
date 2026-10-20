package academy.cashbackmerge.engine;

import academy.cashbackmerge.model.Board;
import academy.cashbackmerge.model.MoveDirection;
import academy.cashbackmerge.model.MoveResult;
import academy.cashbackmerge.model.Tile;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Движок для обработки логики ходов в игре Cashback Merge.
 *
 * <h2>Как устроена логика сдвигов:</h2>
 *
 * <p>Вместо того чтобы писать 4 разных алгоритма под каждое направление, используется единый подход с извлечением
 * линий:
 *
 * <ul>
 *   <li><b>extractLine</b> — считывает 4 ячейки с доски (строку или колонку) в линейный список в зависимости от того,
 *       куда направлен ход.
 *   <li><b>processLine</b> — выполняет универсальное сжатие и слияние плиток к началу списка.
 *   <li><b>writeLine</b> — записывает обработанную линию обратно в матрицу по тем же координатам.
 * </ul>
 *
 * <p><b>Ключевой инвариант:</b> одна плитка не может слиться более одного раза за один ход.
 */
public class GameEngine {

    private record LineResult(List<Tile> tiles, boolean moved, int score) {}

    public MoveResult applyMove(Board currentBoard, MoveDirection move) {

        Tile[][] newGrid = new Tile[Board.SIZE][Board.SIZE];

        boolean moved = false;
        int totalScore = 0;

        for (int i = 0; i < Board.SIZE; i++) {

            List<Tile> line = extractLine(currentBoard, move, i);

            LineResult lineResult = lineProcess(line);

            if (lineResult.moved) {
                moved = true;
            }
            totalScore += lineResult.score;

            writeLine(newGrid, move, i, lineResult.tiles);
        }

        return new MoveResult(new Board(newGrid), moved, totalScore);
    }

    private List<Tile> extractLine(Board board, MoveDirection direction, int lineIndex) {
        List<Tile> line = new ArrayList<>();
        for (int i = 0; i < Board.SIZE; i++) {
            Tile tile =
                    switch (direction) {
                        case UP -> board.getTile(i, lineIndex);
                        case DOWN -> board.getTile(Board.SIZE - 1 - i, lineIndex);
                        case LEFT -> board.getTile(lineIndex, i);
                        case RIGHT -> board.getTile(lineIndex, Board.SIZE - 1 - i);
                    };
            line.add(tile);
        }
        return line;
    }

    private void writeLine(Tile[][] grid, MoveDirection direction, int lineIndex, List<Tile> tiles) {
        for (int i = 0; i < Board.SIZE; i++) {
            Tile tile = tiles.get(i);
            switch (direction) {
                case LEFT -> grid[lineIndex][i] = tile;
                case RIGHT -> grid[lineIndex][Board.SIZE - 1 - i] = tile;
                case UP -> grid[i][lineIndex] = tile;
                case DOWN -> grid[Board.SIZE - 1 - i][lineIndex] = tile;
            }
        }
    }

    private LineResult lineProcess(List<Tile> line) {
        List<Tile> nonNulls = line.stream().filter(Objects::nonNull).toList();

        List<Tile> merged = new ArrayList<>();
        int scoreGained = 0;

        int i = 0;
        while (i < nonNulls.size()) {
            if (i + 1 < nonNulls.size()
                    && nonNulls.get(i).value() == nonNulls.get(i + 1).value()
                    && nonNulls.get(i).value() * 2 <= Tile.MAX_VALUE) {

                int newValue = nonNulls.get(i).value() + nonNulls.get(i + 1).value();
                merged.add(new Tile(newValue));
                scoreGained += newValue;

                i += 2;
            } else {
                merged.add(nonNulls.get(i));
                i++;
            }
        }

        while (merged.size() < Board.SIZE) {
            merged.add(null);
        }

        boolean moved = !line.equals(merged);

        return new LineResult(merged, moved, scoreGained);
    }
}
