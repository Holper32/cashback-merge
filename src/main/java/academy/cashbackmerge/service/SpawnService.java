package academy.cashbackmerge.service;

import academy.cashbackmerge.model.Board;
import academy.cashbackmerge.model.Tile;
import academy.cashbackmerge.config.SpawnRule;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

public class SpawnService {

    private static final int RANDOM_SCALE = 10_000;

    public boolean spawnTile(Board board, List<SpawnRule> spawnRules, Random random) {
        List<Board.Position> empty = board.getEmptyPositions();

        if (empty.isEmpty()) {
            return false;
        }

        Board.Position pos = empty.get(random.nextInt(empty.size()));

        BigDecimal roll = BigDecimal.valueOf(random.nextInt(RANDOM_SCALE)).divide(BigDecimal.valueOf(RANDOM_SCALE));

        BigDecimal comulative = BigDecimal.ZERO;

        int value = spawnRules.getFirst().cashback();

        for (SpawnRule rule : spawnRules) {
            comulative = comulative.add(rule.probability());
            if (roll.compareTo(comulative) < 0) {
                value = rule.cashback();
                break;
            }
        }
        board.setTile(pos.row(), pos.col(), new Tile(value));
        return true;
    }
}
