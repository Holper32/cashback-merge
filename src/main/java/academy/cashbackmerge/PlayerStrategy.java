package academy.cashbackmerge;

import java.util.Random;

public interface PlayerStrategy {
    String getName();

    MoveDirection chooseMove(GameState state, GameEngine engine, Random random);
}
