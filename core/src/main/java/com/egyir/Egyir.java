package com.egyir;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;

/**
 * Slingshot level. Drag the bird back from the fork, release, and the Box2D
 * world carries the shot. The old projectile helpers stay so the class-project
 * equation can still be checked on its own.
 */
public class Egyir extends Game {

    public float gravity3;
    public Vector2 startVelocity = new Vector2();
    public Vector2 startPoint = new Vector2();

    private SpriteBatch batch;
    private ShapeRenderer shapes;
    private BitmapFont font;
    private GlyphLayout layout;
    private Texture pixel;
    private GameAssets assets;
    private KnockoutWorld level;
    private OrthographicCamera worldCamera;
    private OrthographicCamera hudCamera;
    private final Vector3 unproject = new Vector3();
    private float stateTime;

    private static final float CARD_W = 460f;
    private static final float CARD_H = 248f;
    private static final float BUTTON_W = 168f;
    private static final float BUTTON_H = 44f;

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
        batch = new SpriteBatch();
        shapes = new ShapeRenderer();
        font = new BitmapFont();
        font.getData().setScale(1.35f);
        font.setUseIntegerPositions(false);
        layout = new GlyphLayout();
        pixel = whitePixel();
        assets = new GameAssets();
        assets.load();
        level = new KnockoutWorld();
        worldCamera = new OrthographicCamera(KnockoutWorld.VIEW_W, KnockoutWorld.VIEW_H);
        hudCamera = new OrthographicCamera(KnockoutWorld.VIEW_W, KnockoutWorld.VIEW_H);
        hudCamera.position.set(KnockoutWorld.VIEW_W / 2f, KnockoutWorld.VIEW_H / 2f, 0f);
        hudCamera.update();
        Gdx.input.setInputProcessor(new PlayInput());
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        stateTime += delta;
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            retry();
        }
        level.update(delta);
        worldCamera.position.set(level.cameraX(), level.cameraY(), 0f);
        worldCamera.update();

        ScreenUtils.clear(0.09f, 0.08f, 0.07f, 1f);
        batch.setProjectionMatrix(worldCamera.combined);
        batch.begin();
        drawBackdrop();
        drawPieces();
        batch.end();

        shapes.setProjectionMatrix(worldCamera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        drawBand();
        shapes.end();

        batch.begin();
        drawSlingBird();
        drawTrajectory();
        batch.end();

        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();
        drawHud();
        batch.end();
    }

    private void drawBackdrop() {
        int bands = 14;
        float span = KnockoutWorld.WORLD_H - KnockoutWorld.GROUND_TOP;
        float band = span / bands;
        for (int i = 0; i < bands; i++) {
            float t = i / (float) (bands - 1);
            // Horizon is warm, the top of the sky is light blue, so a pan still looks like the field.
            batch.setColor(1f + (0.46f - 1f) * t, 0.81f + (0.75f - 0.81f) * t, 0.61f + (0.86f - 0.61f) * t, 1f);
            batch.draw(pixel, 0f, KnockoutWorld.GROUND_TOP + i * band, KnockoutWorld.WORLD_W, band + 1f);
        }
        batch.setColor(0.62f, 0.46f, 0.28f, 1f);
        batch.draw(pixel, 0f, 0f, KnockoutWorld.WORLD_W, KnockoutWorld.GROUND_TOP);
        batch.setColor(Color.WHITE);
        assets.backgroundImage.draw(batch);
    }

    private void drawPieces() {
        TextureRegion crate = assets.crateAnimation.getKeyFrame(stateTime, true);
        TextureRegion target = assets.monsterBirdAnimation.getKeyFrame(stateTime, true);
        TextureRegion bird = birdFrame();
        for (int i = 0; i < level.pieces.size; i++) {
            Piece piece = level.pieces.get(i);
            if (piece.kind == Piece.Kind.GROUND || piece.dead) {
                continue;
            }
            TextureRegion region = piece.kind == Piece.Kind.BLOCK ? crate : piece.kind == Piece.Kind.TARGET ? target : bird;
            float x = piece.body.getPosition().x * KnockoutWorld.PPM;
            float y = piece.body.getPosition().y * KnockoutWorld.PPM;
            float angle = piece.body.getAngle() * MathUtils.radiansToDegrees;
            batch.draw(region, x - piece.width / 2f, y - piece.height / 2f, piece.width / 2f, piece.height / 2f,
                    piece.width, piece.height, 1f, 1f, angle);
        }
    }

    private void drawSlingBird() {
        if (!level.birdInSling) {
            return;
        }
        TextureRegion bird = assets.birdAnimation.getKeyFrame(stateTime, true);
        float size = 34f;
        batch.draw(bird, level.birdX() - size / 2f, level.birdY() - size / 2f, size, size);
    }

    private void drawTrajectory() {
        if (!level.aiming) {
            return;
        }
        float dot = 10f;
        for (int i = 0; i < level.trajectoryCount; i++) {
            float fade = 1f - (i / (float) level.trajectoryX.length);
            batch.setColor(1f, 1f, 1f, 0.35f + 0.55f * fade);
            batch.draw(assets.targetTexture, level.trajectoryX[i] - dot / 2f, level.trajectoryY[i] - dot / 2f, dot, dot);
        }
        batch.setColor(Color.WHITE);
    }

    private void drawBand() {
        if (!level.birdInSling) {
            return;
        }
        shapes.setColor(0.36f, 0.22f, 0.12f, 1f);
        float x = level.birdX();
        float y = level.birdY();
        shapes.rectLine(KnockoutWorld.FORK_LEFT_X, KnockoutWorld.FORK_Y, x, y, level.aiming ? 5f : 3.5f);
        shapes.rectLine(KnockoutWorld.FORK_RIGHT_X, KnockoutWorld.FORK_Y, x, y, level.aiming ? 5f : 3.5f);
    }

    private TextureRegion birdFrame() {
        if (level.birdInFlight()) {
            for (int i = 0; i < level.pieces.size; i++) {
                Piece piece = level.pieces.get(i);
                if (piece.kind == Piece.Kind.BIRD && !piece.dead) {
                    float vx = piece.body.getLinearVelocity().x;
                    if (vx < -0.2f) {
                        return assets.birdAnimationLeft.getKeyFrame(stateTime, true);
                    }
                    break;
                }
            }
        }
        return assets.birdAnimation.getKeyFrame(stateTime, true);
    }

    private void drawHud() {
        font.getData().setScale(1.35f);
        font.setColor(0.99f, 0.99f, 0.99f, 1f);
        font.draw(batch, "Score " + level.scoreboard.score, 24f, KnockoutWorld.VIEW_H - 22f);
        String shots = "Shots " + level.scoreboard.shotsLeft;
        layout.setText(font, shots);
        font.draw(batch, shots, KnockoutWorld.VIEW_W - 24f - layout.width, KnockoutWorld.VIEW_H - 22f);
        if (level.scoreboard.phase == Scoreboard.Phase.PLAYING && level.birdInSling && !level.aiming) {
            font.getData().setScale(1.15f);
            font.setColor(1f, 1f, 1f, 0.85f);
            String hint = "Drag the bird back, then release";
            layout.setText(font, hint);
            font.draw(batch, hint, (KnockoutWorld.VIEW_W - layout.width) / 2f, 78f);
        }
        if (level.scoreboard.phase != Scoreboard.Phase.PLAYING) {
            drawOutcome();
        }
        font.setColor(Color.WHITE);
    }

    private void drawOutcome() {
        boolean won = level.scoreboard.phase == Scoreboard.Phase.WON;
        float cardX = (KnockoutWorld.VIEW_W - CARD_W) / 2f;
        float cardY = (KnockoutWorld.VIEW_H - CARD_H) / 2f;
        batch.setColor(0.02f, 0.02f, 0.02f, 0.55f);
        batch.draw(pixel, 0f, 0f, KnockoutWorld.VIEW_W, KnockoutWorld.VIEW_H);
        batch.setColor(0.12f, 0.11f, 0.10f, 0.96f);
        batch.draw(pixel, cardX, cardY, CARD_W, CARD_H);
        batch.setColor(Color.WHITE);

        font.getData().setScale(1.8f);
        font.setColor(0.99f, 0.99f, 0.99f, 1f);
        String title = won ? "Level clear" : "Game over";
        layout.setText(font, title);
        font.draw(batch, title, cardX + (CARD_W - layout.width) / 2f, cardY + CARD_H - 48f);

        font.getData().setScale(1.3f);
        String scoreLine = "Score " + level.scoreboard.score;
        layout.setText(font, scoreLine);
        font.draw(batch, scoreLine, cardX + (CARD_W - layout.width) / 2f, cardY + CARD_H - 96f);
        if (won) {
            String bonus = "Unused shots +" + level.scoreboard.unusedShotBonus;
            layout.setText(font, bonus);
            font.setColor(0.75f, 0.75f, 0.75f, 1f);
            font.draw(batch, bonus, cardX + (CARD_W - layout.width) / 2f, cardY + CARD_H - 132f);
        }

        float buttonX = cardX + (CARD_W - BUTTON_W) / 2f;
        float buttonY = cardY + 28f;
        batch.setColor(0.99f, 0.99f, 0.99f, 1f);
        batch.draw(pixel, buttonX, buttonY, BUTTON_W, BUTTON_H);
        font.getData().setScale(1.3f);
        font.setColor(0.09f, 0.08f, 0.07f, 1f);
        layout.setText(font, "Retry");
        font.draw(batch, "Retry", buttonX + (BUTTON_W - layout.width) / 2f, buttonY + 30f);
        batch.setColor(Color.WHITE);
    }

    private boolean retryHit(float screenX, float screenY) {
        if (level.scoreboard.playing()) {
            return false;
        }
        float x = screenX;
        float y = KnockoutWorld.VIEW_H - screenY;
        float cardX = (KnockoutWorld.VIEW_W - CARD_W) / 2f;
        float cardY = (KnockoutWorld.VIEW_H - CARD_H) / 2f;
        float buttonX = cardX + (CARD_W - BUTTON_W) / 2f;
        float buttonY = cardY + 28f;
        return x >= buttonX && x <= buttonX + BUTTON_W && y >= buttonY && y <= buttonY + BUTTON_H;
    }

    private void retry() {
        level.dispose();
        level = new KnockoutWorld();
        stateTime = 0f;
    }

    private Texture whitePixel() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    @Override
    public void resize(int width, int height) {
        // The playfield stays 960×540 on both the desktop window and the page.
    }

    @Override
    public void dispose() {
        if (level != null) {
            level.dispose();
        }
        if (batch != null) {
            batch.dispose();
        }
        if (shapes != null) {
            shapes.dispose();
        }
        if (font != null) {
            font.dispose();
        }
        if (pixel != null) {
            pixel.dispose();
        }
        if (assets != null) {
            assets.dispose();
        }
    }

    private final class PlayInput extends InputAdapter {
        @Override
        public boolean touchDown(int screenX, int screenY, int pointer, int button) {
            if (pointer != 0) {
                return false;
            }
            if (retryHit(screenX, screenY)) {
                retry();
                return true;
            }
            Vector3 world = worldPoint(screenX, screenY);
            return level.tryGrab(world.x, world.y);
        }

        @Override
        public boolean touchDragged(int screenX, int screenY, int pointer) {
            if (pointer != 0 || !level.aiming) {
                return false;
            }
            Vector3 world = worldPoint(screenX, screenY);
            level.drag(world.x, world.y);
            return true;
        }

        @Override
        public boolean touchUp(int screenX, int screenY, int pointer, int button) {
            if (pointer != 0) {
                return false;
            }
            if (level.aiming) {
                level.release();
                return true;
            }
            return false;
        }

        private Vector3 worldPoint(int screenX, int screenY) {
            unproject.set(screenX, screenY, 0f);
            worldCamera.unproject(unproject);
            return unproject;
        }
    }
}
