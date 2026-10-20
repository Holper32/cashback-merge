package academy.cashbackmerge.service;

import academy.cashbackmerge.model.Board;
import academy.cashbackmerge.model.Tile;
import academy.cashbackmerge.config.RewardTier;

import java.math.BigDecimal;
import java.util.List;

public final class RewardService {
    private RewardService() {}

    public static int getMaxTileValue(Board board) {
        int max = 1;
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                Tile t = board.getTile(r, c);
                if (t != null && t.value() > max) {
                    max = t.value();
                }
            }
        }
        return max;
    }

    public static BigDecimal getReward(int maxTileValue, List<RewardTier> tiers) {
        BigDecimal reward = BigDecimal.ZERO;
        if (tiers == null) {
            return reward;
        }
        for (RewardTier tier : tiers) {
            if (maxTileValue >= tier.maxCashback()) {
                reward = tier.reward();
            }
        }
        return reward;
    }
}
