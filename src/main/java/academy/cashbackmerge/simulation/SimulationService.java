package academy.cashbackmerge.simulation;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.engine.GameEngine;
import academy.cashbackmerge.engine.GameInitializer;
import academy.cashbackmerge.engine.GameService;
import academy.cashbackmerge.model.GameState;
import academy.cashbackmerge.model.MoveDirection;
import academy.cashbackmerge.service.RewardService;
import academy.cashbackmerge.service.SpawnService;
import academy.cashbackmerge.strategy.GreedyScoreStrategy;
import academy.cashbackmerge.strategy.PlayerStrategy;
import academy.cashbackmerge.strategy.RandomStrategy;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.TreeMap;

public class SimulationService {

    private static final int DECIMAL_SCALE = 10;

    private final GameEngine gameEngine = new GameEngine();
    private final SpawnService spawnService = new SpawnService();
    private final GameInitializer initializer = new GameInitializer(spawnService);
    private final GameService gameService = new GameService(gameEngine, spawnService);

    private record PlayerResult(int maxTile, int reward, long score) {}

    public SimulationReport simulate(CampaignConfig config, int playersCount, String strategyName, long baseSeed) {
        if (config == null) {
            throw new IllegalArgumentException("Конфигурация не должна быть null");
        }
        if (playersCount <= 0) {
            throw new IllegalArgumentException("Количество игроков должно быть больше 0");
        }
        if (strategyName == null || strategyName.isBlank()) {
            throw new IllegalArgumentException("Название стратегии не должно быть пустым");
        }

        config.validate();

        if (config.maxRewardAllowedRate() == null) {
            throw new IllegalArgumentException("Не задан maxRewardAllowedRate");
        }

        PlayerStrategy strategy = getStrategy(strategyName);

        Map<Integer, Integer> maxTileDistribution = new TreeMap<>();
        Map<Integer, Integer> rewardDistribution = new TreeMap<>();

        long totalScore = 0;
        long maxScore = 0;
        int maxRewardCount = 0;

        Random seedRandom = new Random(baseSeed);

        for (int i = 0; i < playersCount; i++) {
            long playerSeed = seedRandom.nextLong();
            PlayerResult result = simulateSinglePlayer(config, strategy, playerSeed);

            maxTileDistribution.merge(result.maxTile(), 1, Integer::sum);
            rewardDistribution.merge(result.reward(), 1, Integer::sum);

            if (result.maxTile() >= config.maxRewardCashback()) {
                maxRewardCount++;
            }

            totalScore += result.score();
            maxScore = Math.max(maxScore, result.score());
        }

        double averageScore = (double) totalScore / playersCount;

        BigDecimal maxRewardRate = BigDecimal.valueOf(maxRewardCount)
                .divide(BigDecimal.valueOf(playersCount), DECIMAL_SCALE, RoundingMode.HALF_UP);

        String status = maxRewardRate.compareTo(config.maxRewardAllowedRate()) <= 0 ? "OK" : "FAILED";

        return new SimulationReport(
                playersCount,
                config.movesLimit(),
                baseSeed,
                strategy.getName(),
                maxTileDistribution,
                rewardDistribution,
                averageScore,
                maxScore,
                maxRewardRate,
                status);
    }

    private PlayerStrategy getStrategy(String strategyName) {
        return switch (strategyName) {
            case "random" -> new RandomStrategy();
            case "greedy-score" -> new GreedyScoreStrategy();
            default -> throw new IllegalArgumentException("Неизвестная стратегия: " + strategyName);
        };
    }

    private PlayerResult simulateSinglePlayer(CampaignConfig config, PlayerStrategy strategy, long playerSeed) {
        GameState state = initializer.createGame(config, playerSeed);
        Random playerRandom = new Random(playerSeed + 1);

        while (!state.isGameOver()) {
            Optional<MoveDirection> directionOpt = strategy.chooseMove(state, gameEngine, playerRandom);
            if (directionOpt.isEmpty()) {
                break;
            }
            boolean success = gameService.applyMove(state, config, directionOpt.get(), playerRandom);
            if (!success) {
                throw new IllegalStateException(
                        "Стратегия " + strategy.getName() + " выбрала недопустимый ход: " + directionOpt.get());
            }
        }

        int finalMaxTile = RewardService.getMaxTileValue(state.getBoard());
        BigDecimal reward = RewardService.getReward(finalMaxTile, config.rewardTiers());
        int rewardInt = reward.intValueExact();

        return new PlayerResult(finalMaxTile, rewardInt, state.getScore());
    }
}
