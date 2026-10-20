package academy.cashbackmerge.strategy;

import academy.cashbackmerge.engine.GameEngine;
import academy.cashbackmerge.model.GameState;
import academy.cashbackmerge.model.MoveDirection;
import academy.cashbackmerge.model.MoveResult;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class RandomStrategy implements PlayerStrategy {
    @Override
    public String getName() {
        return "random";
    }

    @Override
    public Optional<MoveDirection> chooseMove(GameState state, GameEngine engine, Random random) {
        List<MoveDirection> validMoves = new ArrayList<>();
        for (MoveDirection dir : MoveDirection.values()) {
            MoveResult res = engine.applyMove(state.getBoard(), dir);
            if (res.moved()) {
                validMoves.add(dir);
            }
        }

        if (validMoves.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(validMoves.get(random.nextInt(validMoves.size())));
    }
}
