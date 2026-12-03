package com.egyir;

/**
 * Filenames the game loads from the assets folder. These paths match the class
 * project, so a replacement image dropped in under the same name is picked up
 * on the next launch. Nothing here is loaded by a hard-coded string elsewhere.
 *
 * <p>On-screen size is the texture size divided by the original factors in
 * {@link Egyir}. Placeholder PNGs are sized so those factors produce a readable
 * scene in the 960×540 window. See the README table before swapping art.
 */
public final class AssetPaths {

    public static final String WHITE_CIRCLE = "white-circle.png";
    public static final String SLINGSHOT = "slingshot.png";
    public static final String BACKGROUND = "Full-Background.png";
    public static final String CRATE = "crates.png";
    public static final String MONSTER_1 = "monster-1.png";
    public static final String MONSTER_2 = "monster-2.png";

    /** Right-facing flight frames, {@code frame-1.png} … {@code frame-8.png}. */
    public static final String BIRD_RIGHT_DIR = "";
    public static final String BIRD_LEFT_DIR = "AngryBirdsLeft/";
    public static final String BIRD_UP_DIR = "AngryBirdsUp/";
    public static final String BIRD_DOWN_DIR = "AngryBirdsDown/";

    public static final int BIRD_FRAME_COUNT = 8;

    private AssetPaths() {
    }

    public static String birdFrame(String directory, int frameNumber) {
        return directory + "frame-" + frameNumber + ".png";
    }
}
