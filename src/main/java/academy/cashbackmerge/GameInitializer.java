package academy.cashbackmerge;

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
