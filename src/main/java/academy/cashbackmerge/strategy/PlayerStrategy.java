package academy.cashbackmerge.strategy;

import academy.cashbackmerge.engine.GameEngine;
import academy.cashbackmerge.model.GameState;
import academy.cashbackmerge.model.MoveDirection;
import java.util.Optional;
import java.util.Random;

public interface PlayerStrategy {
    String getName();

    Optional<MoveDirection> chooseMove(GameState state, GameEngine engine, Random random);
}
