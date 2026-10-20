package academy.cashbackmerge.engine;

import academy.cashbackmerge.service.SpawnService;
import academy.cashbackmerge.model.Board;
import academy.cashbackmerge.model.GameState;
import academy.cashbackmerge.config.CampaignConfig;

import java.util.Random;

public class GameInitializer {
    private final SpawnService spawnService;

    public GameInitializer(SpawnService spawnService) {
        this.spawnService = spawnService;
    }

    public GameState createGame(CampaignConfig config, long seed) {

        config.validate();
        Random random = new Random(seed);
        Board board = new Board();

        spawnService.spawnTile(board, config.spawnRules(), random);
        spawnService.spawnTile(board, config.spawnRules(), random);

        return new GameState(board, config.movesLimit());
    }
}
