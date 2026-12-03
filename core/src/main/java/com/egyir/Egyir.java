package com.egyir;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;

/**
 * Slingshot game from the class project. The shot, the bounce checks, and the
 * draw calls are the original {@code render} method, split only so the helpers
 * live in their own files. Frame timing, texture divisors, and the order of
 * the edge tests are unchanged.
 */
public class Egyir extends Game {

    boolean isFired;

    Coord mouse_pos = new Coord(0, 0);

    boolean mouseReleased;

    public boolean mouseReleased() {
        mouseReleased = false;
        return mouseReleased;
    }

    public SpriteBatch batch;

    Sprite backgroundImage;

    Animation<TextureRegion> birdAnimation;
    Animation<TextureRegion> birdAnimationLeft;
    Animation<TextureRegion> birdAnimationUp;
    Animation<TextureRegion> birdAnimationDown;

    Texture birdFrameOne;
    Texture birdFrameTwo;
    Texture birdFrameThree;
    Texture birdFrameFour;
    Texture birdFrameFive;
    Texture birdFrameSix;
    Texture birdFrameSeven;
    Texture birdFrameEight;

    TextureRegion currentBirdFrame;
    TextureRegion currentBirdFrameLeft;
    TextureRegion currentBirdFrameUp;
    TextureRegion currentBirdFrameDown;

    int numOfBirdsFrames = 8;
    int birdXPosition = 90;
    int birdYPosition = 195;
    Bird b = new Bird();
    Vector2 birdStartPosition;

    Coord birdPosition = new Coord(birdXPosition, birdYPosition);

    Vector2 birdInitialStartPosition;

    Animation<TextureRegion> monsterBirdAnimation;
    TextureRegion currentMonsterFrame;
    int numoOfMonsterFrames = 2;

    Animation<TextureRegion> crateAnimation;
    TextureRegion currentCrateFrame;
    int numOfCratesFrames = 2;

    float stateTime;

    int screenWidth;
    int screenHeight;
    int screenX;
    int screenY;
    float t = 0f;

    public BitmapFont bitmapFont;
    public Texture targetTexture;
    public Sprite slingshotSprite;

    float ValueY, ValueX;

    public float gravity3;
    public Vector2 startVelocity = new Vector2();
    public Vector2 startPoint = new Vector2();

    float gravity1;
    Vector2 gravity;

    private float throwAngle = 50;
    private float deltaTime = 0.000001f;
    private Vector2 initialVelocity;

    private ShapeRenderer shapeRenderer;

    private Controller controller;
    private ControllerLogic controllerLogic;

    private GameAssets assets;

    public float getX(float t) {
        return startVelocity.x * t + startPoint.x;
    }

    public float getY(float t) {
        return 0.5f * gravity3 * t * t + startVelocity.y * t + startPoint.y;
    }

    public float getTForGivenX(float x) {
        return (x - startPoint.x) / (startVelocity.x);
    }

    @Override
    public void create() {
        Gdx.input.setInputProcessor(new SlingshotInput(this));

        screenWidth = Gdx.graphics.getWidth();
        screenHeight = Gdx.graphics.getHeight();
        screenX = Gdx.input.getX();
        screenY = Gdx.input.getY();

        batch = new SpriteBatch();

        shapeRenderer = new ShapeRenderer();
        bitmapFont = new BitmapFont();

        gravity1 = -10f;

        assets = new GameAssets();
        assets.load();
        targetTexture = assets.targetTexture;
        slingshotSprite = assets.slingshotSprite;
        backgroundImage = assets.backgroundImage;

        birdFrameOne = assets.birdRight[0];
        birdFrameTwo = assets.birdRight[1];
        birdFrameThree = assets.birdRight[2];
        birdFrameFour = assets.birdRight[3];
        birdFrameFive = assets.birdRight[4];
        birdFrameSix = assets.birdRight[5];
        birdFrameSeven = assets.birdRight[6];
        birdFrameEight = assets.birdRight[7];

        birdAnimation = assets.birdAnimation;
        birdAnimationLeft = assets.birdAnimationLeft;
        birdAnimationUp = assets.birdAnimationUp;
        birdAnimationDown = assets.birdAnimationDown;

        monsterBirdAnimation = assets.monsterBirdAnimation;
        crateAnimation = assets.crateAnimation;

        gravity = new Vector2(0, -9.8f);
        float throwVelocity = Gdx.graphics.getWidth() * .3f;
        System.out.println("THROW VELOCITY: " + throwVelocity);
        float xx = (float) (throwVelocity * Math.sin(throwAngle * Math.PI / 180) - 110);
        float yy = (float) (throwVelocity * Math.cos(throwAngle * Math.PI / 180) - 110);
        initialVelocity = new Vector2(xx, yy);
        System.out.println("INITIAL VELOCITY: " + initialVelocity);
        System.out.print("rotatew: " + startVelocity);
        birdStartPosition = new Vector2(50, 120);

        stateTime = 0f;

        controller = new Controller();
        controllerLogic = new ControllerLogic(controller, new Vector2(128f, 50 + birdXPosition * 0.7f));
    }

    @Override
    public void render() {
        ScreenUtils.clear(1, 0, 0, 1);

        stateTime += Gdx.graphics.getDeltaTime();
        final Vector2 pressedPosition = new Vector2();
        final Vector2 currentPosition = new Vector2();
        final Vector2 tmp = new Vector2();

        currentBirdFrame = birdAnimation.getKeyFrame(stateTime, true);
        currentBirdFrameLeft = birdAnimationLeft.getKeyFrame(stateTime, true);
        currentBirdFrameUp = birdAnimationUp.getKeyFrame(stateTime, true);
        currentBirdFrameDown = birdAnimationDown.getKeyFrame(stateTime, true);

        currentMonsterFrame = monsterBirdAnimation.getKeyFrame(stateTime, true);

        currentCrateFrame = crateAnimation.getKeyFrame(stateTime, true);

        batch.begin();

        float delta = Gdx.graphics.getDeltaTime();

        controllerLogic.update(delta);

        backgroundImage.draw(batch);

        batch.draw(currentMonsterFrame, 550, 70, currentBirdFrame.getRegionWidth() / 25, currentMonsterFrame.getRegionHeight() / 8);
        batch.draw(currentMonsterFrame, 550, 70 + currentMonsterFrame.getRegionHeight() / 8, currentBirdFrame.getRegionWidth() / 25, currentMonsterFrame.getRegionHeight() / 8);
        batch.draw(currentMonsterFrame, 550, 70 + (2 * currentMonsterFrame.getRegionHeight() / 8), currentBirdFrame.getRegionWidth() / 25, currentMonsterFrame.getRegionHeight() / 8);
        batch.draw(currentCrateFrame, (580 - currentBirdFrame.getRegionWidth() / 15) - currentCrateFrame.getRegionWidth() / 3, 70, currentCrateFrame.getRegionWidth() / 5, currentCrateFrame.getRegionHeight() / 5);
        batch.draw(currentCrateFrame, (580 - currentBirdFrame.getRegionWidth() / 15) - currentCrateFrame.getRegionWidth() / 3, (70 + currentCrateFrame.getRegionWidth() / 5), currentCrateFrame.getRegionWidth() / 5, currentCrateFrame.getRegionHeight() / 5);
        batch.draw(currentCrateFrame, (580 - currentBirdFrame.getRegionWidth() / 15) - currentCrateFrame.getRegionWidth() / 3, (70 + 2 * currentCrateFrame.getRegionWidth() / 5), currentCrateFrame.getRegionWidth() / 5, currentCrateFrame.getRegionHeight() / 5);
        batch.draw(currentCrateFrame, (580 - currentBirdFrame.getRegionWidth() / 15) - currentCrateFrame.getRegionWidth() / 3, (70 + 3 * currentCrateFrame.getRegionWidth() / 5), currentCrateFrame.getRegionWidth() / 5, currentCrateFrame.getRegionHeight() / 5);
        batch.draw(currentCrateFrame, (580 - currentBirdFrame.getRegionWidth() / 15) - currentCrateFrame.getRegionWidth() / 3, (70 + 4 * currentCrateFrame.getRegionWidth() / 5), currentCrateFrame.getRegionWidth() / 5, currentCrateFrame.getRegionHeight() / 5);
        batch.draw(currentCrateFrame, (580 - currentBirdFrame.getRegionWidth() / 15) - currentCrateFrame.getRegionWidth() / 3, (70 + 5 * currentCrateFrame.getRegionWidth() / 5), currentCrateFrame.getRegionWidth() / 5, currentCrateFrame.getRegionHeight() / 5);
        batch.draw(currentCrateFrame, (580 - currentBirdFrame.getRegionWidth() / 15) - currentCrateFrame.getRegionWidth() / 3, (70 + 6 * currentCrateFrame.getRegionWidth() / 5), currentCrateFrame.getRegionWidth() / 5, currentCrateFrame.getRegionHeight() / 5);
        batch.end();

        float birdX = 0, birdY = 0;
        float timeSeparation = 1f;
        Vector2 startPointXX = new Vector2();
        Vector2 startPointYY = new Vector2();

        float velocity = 0.003f;

        if (controller.charging) {

            pressedPosition.set(128f, 50 + slingshotSprite.getHeight() * 0.7f);
            currentPosition.set(Gdx.input.getX(), Gdx.graphics.getHeight() - Gdx.input.getY());

            tmp.set(currentPosition).sub(pressedPosition);

            ValueX = tmp.angle();
            System.out.println("ValueXANgle: " + ValueX);
            ValueY = tmp.len();
            System.out.println("ValueYPower: " + ValueY);
            startPointXX.set(ValueY, 0f);
            startPointYY.rotate(ValueX);

            batch.begin();
            batch.draw(currentBirdFrame, Gdx.input.getX(), Gdx.graphics.getHeight() - Gdx.input.getY(), currentBirdFrame.getRegionWidth() / 30, currentBirdFrame.getRegionHeight() / 30);
            birdStartPosition.x = Gdx.input.getX();
            birdStartPosition.y = Gdx.graphics.getHeight() - Gdx.input.getY();
            birdInitialStartPosition = birdStartPosition;

            if (controller.fixedHorizontalDistance) {
                timeSeparation = (15f - Gdx.input.getX()) / (startVelocity.x);
            }

            batch.end();

        } else {

            if (isFired) {
                if (controller.fixedHorizontalDistance)
                    velocity = getTForGivenX(0.004f);
            }

            System.out.println("Outside OF BOUNDS FOR X");

            startVelocity.set(-ValueY, 0f);
            System.out.println("Start velocity power: " + startVelocity);
            startVelocity.rotate(ValueX);
            System.out.println("Start velocity rotate: " + startVelocity);

            birdX = getX(t);
            birdY = getY(t);

            if (birdStartPosition.x >= screenWidth - currentBirdFrame.getRegionWidth() / 25) {
                birdX = -birdX;

                batch.begin();

                batch.draw(currentBirdFrameLeft, birdStartPosition.x, birdStartPosition.y, currentBirdFrame.getRegionWidth() / 30, currentBirdFrame.getRegionHeight() / 30);

                batch.end();

                birdStartPosition.x += birdX;
                birdStartPosition.y += birdY;

                t += 0.00003;
            }

            if (birdStartPosition.x <= 5) {
                birdX = -birdX;

                batch.begin();

                batch.draw(currentBirdFrame, birdStartPosition.x, birdStartPosition.y, currentBirdFrame.getRegionWidth() / 30, currentBirdFrame.getRegionHeight() / 30);

                batch.end();

                birdStartPosition.x += birdX;
                birdStartPosition.y += birdY;

                t += 0.00003;
            }
            if (birdStartPosition.y >= screenHeight - currentBirdFrame.getRegionHeight() / 25) {
                System.out.println("OUTSIDE OF BOUNDS FOR Y");

                birdX = -birdX;
                birdY = -birdY;

                batch.begin();

                batch.draw(currentBirdFrame, birdStartPosition.x, birdStartPosition.y, currentBirdFrame.getRegionWidth() / 30, currentBirdFrame.getRegionHeight() / 30);

                batch.end();

                birdStartPosition.x += birdX;
                birdStartPosition.y += birdY;

                t += 0.00003;
            }
            if (birdStartPosition.y <= 75) {

                System.out.println("OUTSIDE OF BOUNDS FOR Y LEFT");

                birdY = -birdY;

                batch.begin();

                batch.draw(currentBirdFrame, birdStartPosition.x, birdStartPosition.y, currentBirdFrame.getRegionWidth() / 30, currentBirdFrame.getRegionHeight() / 30);

                batch.end();

                birdStartPosition.x += birdX;
                birdStartPosition.y += birdY;

                t += 0.00003;

            } else {

                startVelocity.set(-ValueY, 0f);
                System.out.println("Start velocity power: " + startVelocity);
                startVelocity.rotate(ValueX);
                System.out.println("Start velocity rotate: " + startVelocity);

                birdX = getX(t);
                birdY = getY(t);

                batch.begin();

                batch.draw(currentBirdFrame, birdStartPosition.x, birdStartPosition.y, currentBirdFrame.getRegionWidth() / 30, currentBirdFrame.getRegionHeight() / 30);

                batch.end();

                birdStartPosition.x += birdX;
                birdStartPosition.y += birdY;

                t += 0.00003;
            }
        }

        if (Gdx.input.isKeyPressed(Keys.RIGHT)) {
            controller.power += 10f * Gdx.graphics.getDeltaTime();
        }

        if (Gdx.input.isKeyPressed(Keys.LEFT)) {
            controller.power -= 10f * Gdx.graphics.getDeltaTime();
        }

        if (Gdx.input.isKeyPressed(Keys.NUM_5)) {
            controller.fixedHorizontalDistance = false;
        }

        if (Gdx.input.isKeyPressed(Keys.NUM_6)) {
            controller.fixedHorizontalDistance = true;
        }
    }

    @Override
    public void dispose() {
        if (batch != null) {
            batch.dispose();
        }
        // The class project disposed the batch and the eight right-facing frames.
        disposeFrame(birdFrameOne);
        disposeFrame(birdFrameTwo);
        disposeFrame(birdFrameThree);
        disposeFrame(birdFrameFour);
        disposeFrame(birdFrameFive);
        disposeFrame(birdFrameSix);
        disposeFrame(birdFrameSeven);
        disposeFrame(birdFrameEight);
        if (assets != null) {
            // Those eight frames are assets.birdRight, already disposed above.
            assets.birdRight = new Texture[0];
            assets.dispose();
        }
        if (shapeRenderer != null) {
            shapeRenderer.dispose();
        }
        if (bitmapFont != null) {
            bitmapFont.dispose();
        }
    }

    private static void disposeFrame(Texture texture) {
        if (texture != null) {
            texture.dispose();
        }
    }
}
