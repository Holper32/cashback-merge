package academy.cashbackmerge.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;

public record CampaignConfig(
        @JsonProperty("movesLimit") int movesLimit,
        @JsonProperty("spawnRules") List<SpawnRule> spawnRules,
        @JsonProperty("maxRewardCashback") int maxRewardCashback,
        @JsonProperty("maxRewardAllowedRate") BigDecimal maxRewardAllowedRate,
        @JsonProperty("rewardTiers") List<RewardTier> rewardTiers) {
    public void validate() {
        if (movesLimit <= 0) {
            throw new IllegalArgumentException("movesLimit должен быть больше 0");
        }
        if (spawnRules == null || spawnRules.isEmpty()) {
            throw new IllegalArgumentException("spawnRules не могут быть пустыми");
        }

        BigDecimal sum = BigDecimal.ZERO;
        for (SpawnRule rule : spawnRules) {
            if (rule.cashback() <= 0) {
                throw new IllegalArgumentException("значения кешбека должно быть больше 0");
            }
            if (rule.probability() == null || rule.probability().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Вероятность должна быть > 0");
            }
            sum = sum.add(rule.probability());
        }

        if (sum.compareTo(BigDecimal.ONE) != 0) {
            throw new IllegalArgumentException("Сумма вероятностей должна быть ровно равна 1.0, получено: " + sum);
        }
        if (maxRewardAllowedRate != null
                && (maxRewardAllowedRate.compareTo(BigDecimal.ZERO) < 0
                        || maxRewardAllowedRate.compareTo(BigDecimal.ONE) > 0)) {
            throw new IllegalArgumentException("maxRewardAllowedRate должна быть в диапазоне от 0.0 до 1.0");
        }
    }
}
