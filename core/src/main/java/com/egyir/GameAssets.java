package com.egyir;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * Loads the textures the class project loaded in {@code create}, from
 * {@link AssetPaths}. Filters, sprite placement, and frame timing match
 * the original.
 */
public class GameAssets {

    public Texture targetTexture;
    public Texture slingshotTexture;
    public Sprite slingshotSprite;
    public Texture backgroundTexture;
    public Sprite backgroundImage;

    public Texture[] birdRight = new Texture[AssetPaths.BIRD_FRAME_COUNT];
    public Texture[] birdLeft = new Texture[AssetPaths.BIRD_FRAME_COUNT];
    public Texture[] birdUp = new Texture[AssetPaths.BIRD_FRAME_COUNT];
    public Texture[] birdDown = new Texture[AssetPaths.BIRD_FRAME_COUNT];

    public Animation<TextureRegion> birdAnimation;
    public Animation<TextureRegion> birdAnimationLeft;
    public Animation<TextureRegion> birdAnimationUp;
    public Animation<TextureRegion> birdAnimationDown;

    public Texture monsterBirdFrameOne;
    public Texture monsterBirdFrameTwo;
    public Animation<TextureRegion> monsterBirdAnimation;

    public Texture crateFrameOne;
    public Texture crateFrameTwo;
    public Animation<TextureRegion> crateAnimation;

    public void load() {
        targetTexture = new Texture(Gdx.files.internal(AssetPaths.WHITE_CIRCLE));
        targetTexture.setFilter(TextureFilter.Linear, TextureFilter.Linear);

        slingshotTexture = new Texture(Gdx.files.internal(AssetPaths.SLINGSHOT));
        slingshotTexture.setFilter(TextureFilter.Linear, TextureFilter.Linear);
        slingshotSprite = new Sprite(slingshotTexture);
        slingshotSprite.setPosition(128 - slingshotSprite.getWidth() * 0.5f, 50);

        int backgroundXOrigin = 0;
        int backgroundYOrigin = 0;
        backgroundTexture = new Texture(Gdx.files.internal(AssetPaths.BACKGROUND));
        backgroundImage = new Sprite(backgroundTexture);
        backgroundImage.setOrigin(backgroundXOrigin, backgroundYOrigin);
        backgroundImage.setScale(0.35f);

        loadBirdDirection(birdRight, AssetPaths.BIRD_RIGHT_DIR);
        loadBirdDirection(birdLeft, AssetPaths.BIRD_LEFT_DIR);
        loadBirdDirection(birdUp, AssetPaths.BIRD_UP_DIR);
        loadBirdDirection(birdDown, AssetPaths.BIRD_DOWN_DIR);

        birdAnimation = new Animation<TextureRegion>(0.050f, regions(birdRight));
        birdAnimationLeft = new Animation<TextureRegion>(0.050f, regions(birdLeft));
        birdAnimationUp = new Animation<TextureRegion>(0.050f, regions(birdUp));
        birdAnimationDown = new Animation<TextureRegion>(0.050f, regions(birdDown));

        monsterBirdFrameOne = new Texture(Gdx.files.internal(AssetPaths.MONSTER_1));
        monsterBirdFrameTwo = new Texture(Gdx.files.internal(AssetPaths.MONSTER_2));
        TextureRegion[] monsterFrames = new TextureRegion[]{
                new TextureRegion(monsterBirdFrameOne),
                new TextureRegion(monsterBirdFrameTwo)
        };
        monsterBirdAnimation = new Animation<TextureRegion>(0.090f, monsterFrames);

        // Both crate frames are the same file, as in the class project.
        crateFrameOne = new Texture(Gdx.files.internal(AssetPaths.CRATE));
        crateFrameTwo = new Texture(Gdx.files.internal(AssetPaths.CRATE));
        TextureRegion[] crateFrames = new TextureRegion[]{
                new TextureRegion(crateFrameOne),
                new TextureRegion(crateFrameTwo)
        };
        crateAnimation = new Animation<TextureRegion>(0.90f, crateFrames);
    }

    private static void loadBirdDirection(Texture[] into, String directory) {
        for (int i = 0; i < into.length; i++) {
            into[i] = new Texture(Gdx.files.internal(AssetPaths.birdFrame(directory, i + 1)));
        }
    }

    private static TextureRegion[] regions(Texture[] frames) {
        TextureRegion[] regions = new TextureRegion[frames.length];
        for (int i = 0; i < frames.length; i++) {
            regions[i] = new TextureRegion(frames[i]);
        }
        return regions;
    }

    public void dispose() {
        disposeTexture(targetTexture);
        disposeTexture(slingshotTexture);
        disposeTexture(backgroundTexture);
        disposeAll(birdRight);
        disposeAll(birdLeft);
        disposeAll(birdUp);
        disposeAll(birdDown);
        disposeTexture(monsterBirdFrameOne);
        disposeTexture(monsterBirdFrameTwo);
        disposeTexture(crateFrameOne);
        disposeTexture(crateFrameTwo);
    }

    private static void disposeAll(Texture[] textures) {
        for (Texture texture : textures) {
            disposeTexture(texture);
        }
    }

    private static void disposeTexture(Texture texture) {
        if (texture != null) {
            texture.dispose();
        }
    }
}
