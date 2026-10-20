package academy.cashbackmerge.mandatory.mr2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.cashbackmerge.model.Board;
import academy.cashbackmerge.engine.GameEngine;
import academy.cashbackmerge.model.MoveDirection;
import academy.cashbackmerge.model.MoveResult;
import academy.cashbackmerge.model.Tile;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Обязательные тесты: правила слияния плиток. */
@DisplayName("MR2. Слияние плиток")
class MergeRulesTest {

    private final GameEngine engine = new GameEngine();

    @ParameterizedTest
    @CsvSource({
        "'1,1,.,.', '2,.,.,.'",
        "'1,1,1,.', '2,1,.,.'",
        "'1,1,1,1', '2,2,.,.'",
        "'2,2,4,4', '4,8,.,.'",
    })
    @DisplayName("Сдвиг влево: {0} -> {1}")
    void rowShiftsLeftAndMerges(String before, String expected) {
        Board board = parseRow(before);
        Board expectedBoard = parseRow(expected);

        MoveResult result = engine.applyMove(board, MoveDirection.LEFT);

        assertTrue(result.moved());
        assertBoardsEqualRow(expectedBoard, result.board());
    }

    @Test
    @DisplayName("Одна плитка не сливается дважды за ход: [1,1,2,.] -> [2,2,.,.]")
    void tileDoesNotMergeTwiceInOneMove() {
        Board board = parseRow("1,1,2,.");
        Board expectedBoard = parseRow("2,2,.,.");

        MoveResult result = engine.applyMove(board, MoveDirection.LEFT);

        assertTrue(result.moved());
        assertBoardsEqualRow(expectedBoard, result.board());
    }

    @Test
    @DisplayName("Слияние работает во всех четырёх направлениях")
    void mergeWorksInAllDirections() {
        Tile[][] gridLeft = new Tile[4][4];
        gridLeft[0][0] = new Tile(1);
        gridLeft[0][1] = new Tile(1);
        MoveResult resLeft = engine.applyMove(new Board(gridLeft), MoveDirection.LEFT);
        assertTrue(resLeft.moved());
        assertEquals(new Tile(2), resLeft.board().getTile(0, 0));
        assertNull(resLeft.board().getTile(0, 1));

        Tile[][] gridRight = new Tile[4][4];
        gridRight[0][2] = new Tile(1);
        gridRight[0][3] = new Tile(1);
        MoveResult resRight = engine.applyMove(new Board(gridRight), MoveDirection.RIGHT);
        assertTrue(resRight.moved());
        assertEquals(new Tile(2), resRight.board().getTile(0, 3));
        assertNull(resRight.board().getTile(0, 2));

        Tile[][] gridUp = new Tile[4][4];
        gridUp[0][0] = new Tile(1);
        gridUp[1][0] = new Tile(1);
        MoveResult resUp = engine.applyMove(new Board(gridUp), MoveDirection.UP);
        assertTrue(resUp.moved());
        assertEquals(new Tile(2), resUp.board().getTile(0, 0));
        assertNull(resUp.board().getTile(1, 0));

        Tile[][] gridDown = new Tile[4][4];
        gridDown[2][0] = new Tile(1);
        gridDown[3][0] = new Tile(1);
        MoveResult resDown = engine.applyMove(new Board(gridDown), MoveDirection.DOWN);
        assertTrue(resDown.moved());
        assertEquals(new Tile(2), resDown.board().getTile(3, 0));
        assertNull(resDown.board().getTile(2, 0));
    }

    private Board parseRow(String csv) {
        String[] parts = csv.split(",");
        Tile[][] grid = new Tile[4][4];
        for (int c = 0; c < 4; c++) {
            if (!parts[c].trim().equals(".")) {
                grid[0][c] = new Tile(Integer.parseInt(parts[c].trim()));
            }
        }
        return new Board(grid);
    }

    private void assertBoardsEqualRow(Board expected, Board actual) {
        for (int c = 0; c < 4; c++) {
            assertEquals(expected.getTile(0, c), actual.getTile(0, c));
        }
    }
}
