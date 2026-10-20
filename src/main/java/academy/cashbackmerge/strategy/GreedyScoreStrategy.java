package academy.cashbackmerge.strategy;

import academy.cashbackmerge.engine.GameEngine;
import academy.cashbackmerge.model.GameState;
import academy.cashbackmerge.model.MoveDirection;
import academy.cashbackmerge.model.MoveResult;

import java.util.Random;

public class GreedyScoreStrategy implements PlayerStrategy {
    @Override
    public String getName() {
        return "greedy-score";
    }

    @Override
    public MoveDirection chooseMove(GameState state, GameEngine engine, Random random) {
        MoveDirection bestDir = null;
        int maxScoreGain = -1;

        for (MoveDirection dir : MoveDirection.values()) {
            MoveResult res = engine.applyMove(state.getBoard(), dir);
            if (res.moved()) {
                if (res.score() > maxScoreGain) {
                    maxScoreGain = res.score();
                    bestDir = dir;
                }
            }
        }

        if (bestDir == null) {
            for (MoveDirection dir : MoveDirection.values()) {
                MoveResult res = engine.applyMove(state.getBoard(), dir);
                if (res.moved()) {
                    return dir;
                }
            }
        }
        return bestDir;
    }
}
