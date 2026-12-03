package com.egyir;

/**
 * Points, remaining shots, and whether the level is still going.
 * A block or a target scores once. Clearing the last target adds the unused-shot bonus.
 */
public final class Scoreboard {

    public static final int BLOCK_POINTS = 100;
    public static final int TARGET_POINTS = 500;
    public static final int UNUSED_SHOT_POINTS = 1000;
    public static final int STARTING_SHOTS = 4;

    public enum Phase {
        PLAYING, WON, LOST
    }

    public int score;
    public int shotsLeft = STARTING_SHOTS;
    public int targetsLeft;
    public int blocksLeft;
    public int unusedShotBonus;
    public Phase phase = Phase.PLAYING;

    public void reset(int targets, int blocks) {
        score = 0;
        shotsLeft = STARTING_SHOTS;
        targetsLeft = targets;
        blocksLeft = blocks;
        unusedShotBonus = 0;
        phase = Phase.PLAYING;
    }

    public void launch() {
        if (phase != Phase.PLAYING || shotsLeft <= 0) {
            return;
        }
        shotsLeft--;
    }

    public void blockDestroyed() {
        if (phase != Phase.PLAYING) {
            return;
        }
        score += BLOCK_POINTS;
        blocksLeft = Math.max(0, blocksLeft - 1);
    }

    public void targetDestroyed() {
        if (phase != Phase.PLAYING) {
            return;
        }
        score += TARGET_POINTS;
        targetsLeft = Math.max(0, targetsLeft - 1);
    }

    /**
     * Apply the win bonus after every body removed this step has been scored,
     * so a block that breaks on the same hit as the last target still counts.
     */
    public void resolve() {
        if (phase != Phase.PLAYING || targetsLeft > 0) {
            return;
        }
        phase = Phase.WON;
        unusedShotBonus = shotsLeft * UNUSED_SHOT_POINTS;
        score += unusedShotBonus;
    }

    /** Call when the current bird has stopped or left, and no other bird is in the air. */
    public void shotFinished() {
        if (phase != Phase.PLAYING) {
            return;
        }
        if (shotsLeft == 0 && targetsLeft > 0) {
            phase = Phase.LOST;
        }
    }

    public boolean playing() {
        return phase == Phase.PLAYING;
    }
}
