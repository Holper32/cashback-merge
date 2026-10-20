package academy.cashbackmerge.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record RewardTier(
        @JsonProperty("maxCashback") int maxCashback,
        @JsonProperty("reward") BigDecimal reward) {}
