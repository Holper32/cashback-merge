package academy.cashbackmerge.simulation;

import academy.cashbackmerge.config.CampaignConfig;
import academy.cashbackmerge.config.ConfigLoader;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class SimulationCompareService {

    private static final double PERCENT_MULTIPLIER = 100.0;

    private SimulationCompareService() {}

    public static String compare(List<File> configFiles, int players, String strategy, long seed) throws IOException {
        SimulationService simService = new SimulationService();
        List<SimulationReport> reports = new ArrayList<>();

        for (File file : configFiles) {
            CampaignConfig config = ConfigLoader.loadConfig(file);
            reports.add(simService.simulate(config, players, strategy, seed));
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Сравнение кампаний Cashback Merge\n\n");
        sb.append("| Файл конфига | Игроков | Лимит | Ср. Score | Макс. Score | Доля макс. наград | Статус |\n");
        sb.append("|---|---|---|---|---|---|---|\n");

        for (int i = 0; i < configFiles.size(); i++) {
            File f = configFiles.get(i);
            SimulationReport r = reports.get(i);
            sb.append(String.format(
                    "| %s | %d | %d | %.2f | %d | %.2f%% | **%s** |\n",
                    f.getName(),
                    r.playersCount(),
                    r.movesLimit(),
                    r.averageScore(),
                    r.maxScore(),
                    r.maxRewardRate().doubleValue() * PERCENT_MULTIPLIER,
                    r.status()));
        }
        return sb.toString();
    }
}
