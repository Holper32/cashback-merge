package academy.cashbackmerge;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record SpawnRule(
        @JsonProperty("cashback") int cashback,
        @JsonProperty("probability") BigDecimal probability) {}
