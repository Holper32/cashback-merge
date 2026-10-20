package academy.cashbackmerge.mandatory.mr1;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.RewardTier;
import academy.cashbackmerge.config.SpawnRule;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Обязательные тесты: конфиг кампании. */
@DisplayName("MR1. Конфиг кампании")
class ConfigValidationTest {

    @Test
    @DisplayName("Валидный конфиг принимается")
    void validConfigIsAccepted() {
        CampaignConfig config = new CampaignConfig(
                10,
                List.of(new SpawnRule(1, new BigDecimal("0.85")), new SpawnRule(2, new BigDecimal("0.15"))),
                16,
                new BigDecimal("0.20"),
                List.of(new RewardTier(16, new BigDecimal("100"))));
        assertDoesNotThrow(config::validate);
    }

    @Test
    @DisplayName("Сумма вероятностей spawn-правил не равна 1 — конфиг отклоняется")
    void probabilitiesNotSummingToOneAreRejected() {
        CampaignConfig config = new CampaignConfig(
                10,
                List.of(new SpawnRule(1, new BigDecimal("0.85")), new SpawnRule(2, new BigDecimal("0.14"))),
                16,
                new BigDecimal("0.20"),
                List.of(new RewardTier(16, new BigDecimal("100"))));
        assertThrows(IllegalArgumentException.class, config::validate);
    }

    @Test
    @DisplayName("movesLimit <= 0 — конфиг отклоняется")
    void nonPositiveMovesLimitIsRejected() {
        CampaignConfig config = new CampaignConfig(
                0,
                List.of(new SpawnRule(1, new BigDecimal("0.85")), new SpawnRule(2, new BigDecimal("0.15"))),
                16,
                new BigDecimal("0.20"),
                List.of(new RewardTier(16, new BigDecimal("100"))));
        assertThrows(IllegalArgumentException.class, config::validate);
    }

    @Test
    @DisplayName("Пустой список spawn-правил — конфиг отклоняется")
    void emptySpawnRulesAreRejected() {
        CampaignConfig config = new CampaignConfig(0, List.of(), 16, new BigDecimal("0.20"), List.of());
        assertThrows(IllegalArgumentException.class, config::validate);
    }
}
