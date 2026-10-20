package academy.cashbackmerge.service;

import academy.cashbackmerge.ui.BoardPrinter;
import academy.cashbackmerge.engine.GameEngine;
import academy.cashbackmerge.engine.GameInitializer;
import academy.cashbackmerge.engine.GameService;
import academy.cashbackmerge.model.GameState;
import academy.cashbackmerge.model.MoveDirection;
import academy.cashbackmerge.config.CampaignConfig;

import java.util.List;
import java.util.Random;

public class GameReplayService {
    private final GameEngine gameEngine = new GameEngine();
    private final SpawnService spawnService = new SpawnService();
    private final GameInitializer initializer = new GameInitializer(spawnService);
    private final GameService gameService = new GameService(gameEngine, spawnService);

    public void replay(CampaignConfig config, long seed, List<MoveDirection> moves) {
        GameState state = initializer.createGame(config, seed);
        Random random = new Random(seed + 1);

        System.out.println("=== Начало реплея (Seed: " + seed + ") ===");
        System.out.println(BoardPrinter.printToString(state.getBoard()));

        int step = 1;
        for (MoveDirection dir : moves) {
            System.out.println("Шаг " + step++ + ": Ход -> " + dir);
            boolean moved = gameService.applyMove(state, config, dir, random);
            System.out.println(BoardPrinter.printToString(state.getBoard()));
            System.out.println("Score: " + state.getScore() + (moved ? "" : " (Невалидный ход)") + "\n");
        }
    }
}
