package academy.cashbackmerge.mandatory.mr2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.RewardTier;
import academy.cashbackmerge.config.SpawnRule;
import academy.cashbackmerge.engine.GameEngine;
import academy.cashbackmerge.engine.GameService;
import academy.cashbackmerge.model.Board;
import academy.cashbackmerge.model.GameState;
import academy.cashbackmerge.model.MoveDirection;
import academy.cashbackmerge.model.MoveResult;
import academy.cashbackmerge.model.Tile;
import academy.cashbackmerge.service.SpawnService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: движок ходов — что считается ходом и что после него происходит. */
@DisplayName("MR2. Движок ходов")
class MoveEngineTest {

    private final GameEngine gameEngine = new GameEngine();
    private final SpawnService spawnService = new SpawnService();
    private final GameService gameService = new GameService(gameEngine, spawnService);

    private CampaignConfig config(int movesLimit) {
        return new CampaignConfig(
                movesLimit,
                List.of(new SpawnRule(1, new BigDecimal("1.0"))),
                16,
                new BigDecimal("0.20"),
                List.of(new RewardTier(16, new BigDecimal("100"))));
    }

    @Test
    @DisplayName("Невалидный ход не меняет поле, не тратит ход и не создаёт плитку")
    void invalidMoveChangesNothing() {
        Tile[][] grid = new Tile[4][4];
        grid[0][0] = new Tile(2);
        Board board = new Board(grid);
        GameState state = new GameState(board, 10);

        MoveResult result = gameEngine.applyMove(state.getBoard(), MoveDirection.LEFT);

        assertBoardsEqualRow(result.board(), board);
        assertFalse(result.moved());
    }

    @Test
    @DisplayName("После валидного хода появляется ровно одна новая плитка")
    void validMoveSpawnsExactlyOneTile() {
        Board board = new Board();
        board.setTile(0, 0, new Tile(2));

        GameState state = new GameState(board, 10);

        boolean moved = gameService.applyMove(state, config(10), MoveDirection.RIGHT, new Random(42));

        assertTrue(moved);
        int count = 0;
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                if (state.getBoard().getTile(r, c) != null) {
                    count++;
                }
            }
        }
        assertEquals(2, count);
    }

    @Test
    @DisplayName("После N валидных ходов игра завершена")
    void gameEndsAfterMovesLimit() {
        Tile[][] grid = new Tile[4][4];
        grid[0][0] = new Tile(2);
        grid[0][1] = new Tile(2);
        grid[3][3] = new Tile(2);
        Board board = new Board(grid);
        GameState state = new GameState(board, 3);

        gameService.applyMove(state, config(3), MoveDirection.RIGHT, new Random(42));
        gameService.applyMove(state, config(3), MoveDirection.RIGHT, new Random(42));
        gameService.applyMove(state, config(3), MoveDirection.RIGHT, new Random(42));

        assertTrue(state.isGameOver());
    }

    @Test
    @DisplayName("Достижение плитки 32% не заканчивает игру — доигрываем до лимита ходов")
    void reachingMaxTileDoesNotEndGame() {
        Board board = new Board();
        board.setTile(0, 0, new Tile(16));
        board.setTile(0, 1, new Tile(16));

        GameState state = new GameState(board, 3);

        gameService.applyMove(state, config(3), MoveDirection.LEFT, new Random(3));

        assertEquals(32, state.getBoard().getTile(0, 0).value());
        assertFalse(state.isGameOver());
        gameService.applyMove(state, config(3), MoveDirection.DOWN, new Random(3));
        gameService.applyMove(state, config(3), MoveDirection.UP, new Random(3));
        assertTrue(state.isGameOver());
    }

    @Test
    @DisplayName("Score считается по правилам и растёт только при слияниях")
    void scoreIsCalculatedOnMerges() {
        Board board = new Board();
        board.setTile(0, 0, new Tile(2));
        board.setTile(0, 1, new Tile(2));
        board.setTile(0, 2, new Tile(4));
        board.setTile(0, 3, new Tile(4));

        MoveResult result = gameEngine.applyMove(board, MoveDirection.LEFT);

        assertEquals(12, result.score());
        assertEquals(4, result.board().getTile(0, 0).value());
        assertEquals(8, result.board().getTile(0, 1).value());
    }

    private void assertBoardsEqualRow(Board expected, Board actual) {
        for (int c = 0; c < 4; c++) {
            assertEquals(expected.getTile(0, c), actual.getTile(0, c));
        }
    }
}
