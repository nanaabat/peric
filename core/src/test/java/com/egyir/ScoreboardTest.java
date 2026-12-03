package com.egyir;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScoreboardTest {

    @Test
    void blocksAndTargetsScoreOnceAndAClearAwardsUnusedShots() {
        Scoreboard board = new Scoreboard();
        board.reset(2, 3);
        board.launch();
        board.blockDestroyed();
        board.targetDestroyed();
        assertEquals(Scoreboard.BLOCK_POINTS + Scoreboard.TARGET_POINTS, board.score);
        assertEquals(Scoreboard.Phase.PLAYING, board.phase);

        board.targetDestroyed();
        board.resolve();
        int bonus = 3 * Scoreboard.UNUSED_SHOT_POINTS;
        assertEquals(Scoreboard.Phase.WON, board.phase);
        assertEquals(Scoreboard.BLOCK_POINTS + 2 * Scoreboard.TARGET_POINTS + bonus, board.score);
        assertEquals(bonus, board.unusedShotBonus);

        int frozen = board.score;
        board.blockDestroyed();
        board.targetDestroyed();
        assertEquals(frozen, board.score);
    }

    @Test
    void runningOutOfShotsWithTargetsLeftIsGameOver() {
        Scoreboard board = new Scoreboard();
        board.reset(1, 1);
        for (int i = 0; i < Scoreboard.STARTING_SHOTS; i++) {
            board.launch();
        }
        board.shotFinished();
        assertEquals(Scoreboard.Phase.LOST, board.phase);
        assertEquals(0, board.score);
    }

    @Test
    void aClearDoesNotBecomeGameOverWhenTheBirdLands() {
        Scoreboard board = new Scoreboard();
        board.reset(1, 0);
        board.launch();
        board.targetDestroyed();
        board.resolve();
        board.shotFinished();
        assertEquals(Scoreboard.Phase.WON, board.phase);
    }
}
