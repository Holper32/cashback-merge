package academy.cashbackmerge.mandatory.mr3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.RewardTier;
import academy.cashbackmerge.config.SpawnRule;
import academy.cashbackmerge.model.Board;
import academy.cashbackmerge.model.Tile;
import academy.cashbackmerge.service.RewardService;
import academy.cashbackmerge.service.SpawnService;
import academy.cashbackmerge.simulation.SimulationReport;
import academy.cashbackmerge.simulation.SimulationService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: награды, симуляция и отчёт. */
@DisplayName("MR3. Награды и симуляция")
class RewardAndSimulationTest {

    @Test
    @DisplayName("Максимальная плитка 16% даёт награду соответствующего tier")
    void rewardMatchesHighestTile() {
        List<RewardTier> tiers = List.of(
                new RewardTier(4, new BigDecimal("10")),
                new RewardTier(8, new BigDecimal("50")),
                new RewardTier(16, new BigDecimal("100")));

        BigDecimal reward = RewardService.getReward(16, tiers);
        assertEquals(0, reward.compareTo(new BigDecimal("100")));
    }

    @Test
    @DisplayName("Weighted random учитывает вероятности из конфига")
    void spawnRespectsConfiguredProbabilities() {
        SpawnService spawnService = new SpawnService();
        List<SpawnRule> rules =
                List.of(new SpawnRule(1, new BigDecimal("0.85")), new SpawnRule(2, new BigDecimal("0.15")));

        Random random = new Random(42);
        int count1 = 0;
        int count2 = 0;

        for (int i = 0; i < 10_000; i++) {
            Board board = new Board();
            spawnService.spawnTile(board, rules, random);

            for (int r = 0; r < Board.SIZE; r++) {
                for (int c = 0; c < Board.SIZE; c++) {
                    Tile t = board.getTile(r, c);
                    if (t != null) {
                        if (t.value() == 1) {
                            count1++;
                        } else if (t.value() == 2) {
                            count2++;
                        }
                    }
                }
            }
        }

        assertEquals(10_000, count1 + count2);

        assertTrue(count1 > count2, "Плитка 1% должна выпадать чаще");
        assertTrue(count1 > 8_000, "Плитки 1% должно быть около 85%");
    }

    @Test
    @DisplayName("Отчёт содержит распределение максимальных плиток и наград")
    void reportContainsDistributions() {
        Map<Integer, Integer> maxTileDist = new TreeMap<>();
        maxTileDist.put(16, 5);

        Map<Integer, Integer> rewardDist = new TreeMap<>();
        rewardDist.put(100, 5);

        SimulationReport report = new SimulationReport(
                10, 10, 42L, "random", maxTileDist, rewardDist, 100.0, 120L, BigDecimal.ZERO, "OK");

        String markdown = report.toMarkdown();

        assertTrue(markdown.contains("Распределение максимальных плиток"));
        assertTrue(markdown.contains("Распределение наград"));
    }

    @Test
    @DisplayName("Отчёт содержит долю игроков с максимальной наградой")
    void reportContainsMaxRewardRate() {
        SimulationReport report = new SimulationReport(
                100, 10, 42L, "random", new TreeMap<>(), new TreeMap<>(), 100.0, 150L, new BigDecimal("0.15"), "OK");

        String markdown = report.toMarkdown();
        assertTrue(markdown.contains("0.15"));
    }

    @Test
    @DisplayName("Статус OK, если actualMaxRewardRate <= maxRewardAllowedRate, иначе FAILED")
    void reportStatusReflectsBusinessConstraint() {
        SimulationService simService = new SimulationService();

        CampaignConfig strictConfig = new CampaignConfig(
                10,
                List.of(new SpawnRule(1, BigDecimal.ONE)),
                1,
                new BigDecimal("0.0"),
                List.of(new RewardTier(1, BigDecimal.TEN)));

        CampaignConfig looseConfig = new CampaignConfig(
                10,
                List.of(new SpawnRule(1, BigDecimal.ONE)),
                1,
                new BigDecimal("1.0"),
                List.of(new RewardTier(1, BigDecimal.TEN)));

        SimulationReport strictReport = simService.simulate(strictConfig, 100, "random", 42L);
        SimulationReport looseReport = simService.simulate(looseConfig, 100, "random", 42L);

        assertEquals("FAILED", strictReport.status());
        assertEquals("OK", looseReport.status());
    }
}
