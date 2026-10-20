package academy.cashbackmerge.ui;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.ConfigLoader;
import academy.cashbackmerge.engine.GameEngine;
import academy.cashbackmerge.engine.GameInitializer;
import academy.cashbackmerge.engine.GameService;
import academy.cashbackmerge.model.GameState;
import academy.cashbackmerge.model.MoveDirection;
import academy.cashbackmerge.service.GameReplayService;
import academy.cashbackmerge.service.RewardService;
import academy.cashbackmerge.service.SpawnService;
import academy.cashbackmerge.simulation.SimulationCompareService;
import academy.cashbackmerge.simulation.SimulationReport;
import academy.cashbackmerge.simulation.SimulationService;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CliApplication {

    private static final Logger LOG = LoggerFactory.getLogger(CliApplication.class);

    public void run(String[] args) {
        if (args == null || args.length == 0) {
            System.out.println("Введите команды!!!");
            return;
        }

        String command = args[0];
        Map<String, String> params = parseArgs(args);

        try {
            switch (command) {
                case "simulate" -> runSimulate(params);
                case "compare" -> runCompare(params);
                case "replay" -> runReplay(params);
                case "play" -> runPlay(params);
                default -> {
                    System.err.println("Неизвестная команда: " + command);
                }
            }
        } catch (IOException e) {
            System.err.println("Ошибка ввода-вывода: " + e.getMessage());
            LOG.error("Ошибка ввода-вывода", e);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("Ошибка выполнения: " + e.getMessage());
            LOG.error("Ошибка выполнения", e);
        }
    }

    private void runSimulate(Map<String, String> params) throws IOException {
        String configPath = getRequired(params, "--config");
        int players = Integer.parseInt(getRequired(params, "--players"));
        String strategy = getRequired(params, "--strategy");
        long seed = Long.parseLong(getRequired(params, "--seed"));
        String outputPath = params.get("--output");

        CampaignConfig config = ConfigLoader.loadConfig(new File(configPath));
        SimulationService simService = new SimulationService();
        SimulationReport report = simService.simulate(config, players, strategy, seed);

        if (outputPath != null && !outputPath.isBlank()) {
            ReportWriter.write(report, Path.of(outputPath));
            System.out.println("Отчет сохранен в: " + outputPath);
        } else {
            System.out.println("\n" + report.toMarkdown());
        }
    }

    private void runCompare(Map<String, String> params) throws IOException {
        String configsStr = getRequired(params, "--configs");
        int players = Integer.parseInt(getRequired(params, "--players"));
        String strategy = getRequired(params, "--strategy");
        long seed = Long.parseLong(getRequired(params, "--seed"));

        List<File> configFiles = Arrays.stream(configsStr.split(","))
                .map(String::trim)
                .map(File::new)
                .toList();

        String result = SimulationCompareService.compare(configFiles, players, strategy, seed);
        System.out.println(result);
    }

    private void runReplay(Map<String, String> params) throws IOException {
        String configPath = getRequired(params, "--config");
        long seed = Long.parseLong(getRequired(params, "--seed"));
        String movesStr = getRequired(params, "--moves");

        CampaignConfig config = ConfigLoader.loadConfig(new File(configPath));

        List<MoveDirection> moves = Arrays.stream(movesStr.split(","))
                .map(String::trim)
                .map(String::toUpperCase)
                .map(MoveDirection::valueOf)
                .toList();

        GameReplayService replayService = new GameReplayService();
        replayService.replay(config, seed, moves);
    }

    private void runPlay(Map<String, String> params) throws IOException {
        String configPath = getRequired(params, "--config");
        long seed = params.containsKey("--seed") ? Long.parseLong(params.get("--seed")) : System.currentTimeMillis();

        CampaignConfig config = ConfigLoader.loadConfig(new File(configPath));

        GameEngine engine = new GameEngine();
        SpawnService spawnService = new SpawnService();
        GameInitializer initializer = new GameInitializer(spawnService);
        GameService gameService = new GameService(engine, spawnService);

        GameState state = initializer.createGame(config, seed);
        Random random = new Random(seed + 1);
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        System.out.println("=== Добро пожаловать в Cashback Merge! ===");
        System.out.println("Управление: W (вверх), S (вниз), A (влево), D (вправо). Q - выход.");
        System.out.println("Seed: " + seed);

        while (!state.isGameOver()) {
            System.out.println(BoardPrinter.printToString(state.getBoard()));

            int maxTile = RewardService.getMaxTileValue(state.getBoard());
            BigDecimal currentReward = RewardService.getReward(maxTile, config.rewardTiers());

            System.out.println("Ходов осталось: " + state.getMovesLeft());
            System.out.println("Текущий Score: " + state.getScore() + " | Награда: " + currentReward);
            System.out.print("Твой ход (W/A/S/D, Q - выход): ");

            String input = scanner.nextLine().trim().toUpperCase();

            if ("Q".equals(input)) {
                System.out.println("Выход из игры.");
                break;
            }

            MoveDirection dir =
                    switch (input) {
                        case "W" -> MoveDirection.UP;
                        case "S" -> MoveDirection.DOWN;
                        case "A" -> MoveDirection.LEFT;
                        case "D" -> MoveDirection.RIGHT;
                        default -> null;
                    };

            if (dir == null) {
                System.out.println("Неверный ввод! Используй W, A, S, D.");
                continue;
            }

            boolean moved = gameService.applyMove(state, config, dir, random);
            if (!moved) {
                System.out.println("В эту сторону ходить нельзя (ничего не меняется).");
            }
        }

        if (state.isGameOver()) {
            System.out.println("\n=== ИГРА ОКОНЧЕНА ===");
            System.out.println(BoardPrinter.printToString(state.getBoard()));
            int maxTile = RewardService.getMaxTileValue(state.getBoard());
            System.out.println("Итоговый Score: " + state.getScore());
            System.out.println("Максимальная плитка: " + maxTile + "%");
            System.out.println("Твоя награда: " + RewardService.getReward(maxTile, config.rewardTiers()));
        }
    }

    private String getRequired(Map<String, String> params, String key) {
        String val = params.get(key);
        if (val == null || val.isBlank()) {
            throw new IllegalArgumentException("Отсутствует обязательный параметр: " + key);
        }
        return val;
    }

    private Map<String, String> parseArgs(String[] args) {
        Map<String, String> map = new HashMap<>();
        for (int i = 1; i < args.length - 1; i += 2) {
            if (args[i].startsWith("--")) {
                map.put(args[i], args[i + 1]);
            }
        }
        return map;
    }
}
