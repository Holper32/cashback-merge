package academy.cashbackmerge;

import java.util.Random;

public class GameService {
    private final GameEngine gameEngine;
    private final SpawnService spawnService;

    public GameService(GameEngine gameEngine, SpawnService spawnService) {
        this.gameEngine = gameEngine;
        this.spawnService = spawnService;
    }

    public boolean applyMove(GameState state, CampaignConfig config, MoveDirection direction, Random random) {
        if (state.isGameOver()) {
            return false;
        }

        MoveResult result = gameEngine.applyMove(state.getBoard(), direction);

        if (!result.moved()) {
            return false;
        }

        state.setBoard(result.board());
        state.addScore(result.score());
        state.decrementMoves();

        spawnService.spawnTile(state.getBoard(), config.spawnRules(), random);

        return true;
    }
}
