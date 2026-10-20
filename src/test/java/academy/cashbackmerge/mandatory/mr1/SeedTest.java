package academy.cashbackmerge.mandatory.mr1;

import static org.junit.jupiter.api.Assertions.assertEquals;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.RewardTier;
import academy.cashbackmerge.config.SpawnRule;
import academy.cashbackmerge.engine.GameInitializer;
import academy.cashbackmerge.model.Board;
import academy.cashbackmerge.model.GameState;
import academy.cashbackmerge.service.SpawnService;
import academy.cashbackmerge.simulation.SimulationReport;
import academy.cashbackmerge.simulation.SimulationService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: воспроизводимость по seed. */
@DisplayName("MR1. Воспроизводимость по seed")
class SeedTest {

    CampaignConfig config = new CampaignConfig(
            10,
            List.of(new SpawnRule(1, new BigDecimal("0.85")), new SpawnRule(2, new BigDecimal("0.15"))),
            16,
            new BigDecimal("0.20"),
            List.of(new RewardTier(16, BigDecimal.TEN)));

    @Test
    @DisplayName("Одинаковый конфиг и seed дают одинаковое начальное поле")
    void sameConfigAndSeedProduceSameInitialBoard() {

        GameInitializer initializer = new GameInitializer(new SpawnService());

        GameState firstGame = initializer.createGame(config, 42L);
        GameState secondGame = initializer.createGame(config, 42L);
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                assertEquals(
                        firstGame.getBoard().getTile(row, col),
                        secondGame.getBoard().getTile(row, col));
            }
        }
    }

    @Test
    @DisplayName("Одинаковый конфиг, seed и стратегия дают одинаковый отчёт симуляции")
    void sameInputsProduceSameSimulationReport() {

        SimulationService simService = new SimulationService();

        SimulationReport report1 = simService.simulate(config, 100, "random", 42L);
        SimulationReport report2 = simService.simulate(config, 100, "random", 42L);

        assertEquals(report1, report2);
    }
}
