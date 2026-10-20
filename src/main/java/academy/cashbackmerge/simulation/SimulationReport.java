package academy.cashbackmerge.simulation;

import java.math.BigDecimal;
import java.util.Map;

public record SimulationReport(
        int playersCount,
        int movesLimit,
        long seed,
        String strategy,
        Map<Integer, Integer> maxTileDistribution,
        Map<Integer, Integer> rewardDistribution,
        double averageScore,
        long maxScore,
        BigDecimal maxRewardRate,
        String status) {

    public String toMarkdown() {
        StringBuilder sb = new StringBuilder();
        sb.append("# Отчет о симуляции кампании\n\n");
        sb.append("- **Число игроков:** ").append(playersCount).append("\n");
        sb.append("- **Лимит ходов:** ").append(movesLimit).append("\n");
        sb.append("- **Seed:** ").append(seed).append("\n");
        sb.append("- **Стратегия:** ").append(strategy).append("\n");
        sb.append("- **Средний score:** ")
                .append(String.format("%.2f", averageScore))
                .append("\n");
        sb.append("- **Максимальный score:** ").append(maxScore).append("\n");
        sb.append("- **Доля игроков с макс. наградой:** ").append(maxRewardRate).append("\n");
        sb.append("- **Статус проверки (OK / FAILED):** **").append(status).append("**\n\n");

        sb.append("## Распределение максимальных плиток\n");
        maxTileDistribution.forEach((tile, count) ->
                sb.append("- Плитка ").append(tile).append("%: ").append(count).append(" игроков\n"));
        sb.append("\n## Распределение наград\n");
        rewardDistribution.forEach((reward, count) -> sb.append("- Награда ")
                .append(reward)
                .append(": ")
                .append(count)
                .append(" игроков\n"));
        return sb.toString();
    }
}
