package academy.cashbackmerge;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

public class SpawnService {
    public void spawnTile(Board board, List<SpawnRule> spawnRules, Random random) {
        List<Board.Position> empty = board.getEmptyPositions();

        if (empty.isEmpty()) {
            throw new IllegalArgumentException("Не осталось свободных клеток");
        }

        Board.Position pos = empty.get(random.nextInt(empty.size()));

        BigDecimal roll = BigDecimal.valueOf(random.nextInt(10_000)).divide(BigDecimal.valueOf(10_000));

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
    }
}
