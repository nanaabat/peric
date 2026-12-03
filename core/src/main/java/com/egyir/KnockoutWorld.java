package com.egyir;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Contact;
import com.badlogic.gdx.physics.box2d.ContactImpulse;
import com.badlogic.gdx.physics.box2d.ContactListener;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;

/**
 * One level: a slingshot, a crate structure, enemy birds, and a Box2D world.
 * Pixels are the drawing space. Box2D runs in meters ({@link #PPM} pixels each).
 */
public final class KnockoutWorld implements ContactListener {

    public static final float PPM = 32f;
    public static final float VIEW_W = 960f;
    public static final float VIEW_H = 540f;
    public static final float WORLD_W = 1760f;
    public static final float WORLD_H = 860f;
    public static final float GRAVITY = -11.5f;
    public static final float GROUND_TOP = 96f;

    public static final float ANCHOR_X = 148f;
    public static final float ANCHOR_Y = 196f;
    public static final float FORK_LEFT_X = 124f;
    public static final float FORK_RIGHT_X = 172f;
    public static final float FORK_Y = 236f;
    public static final float MAX_PULL = 120f;
    public static final float MAX_SPEED = 22f;
    public static final float MIN_PULL = 18f;

    private static final float BIRD_RADIUS = 16f;
    private static final float CRATE = 46f;
    private static final float TARGET_RADIUS = 18f;
    private static final float HIT_IMPULSE = 2.4f;

    public final Scoreboard scoreboard = new Scoreboard();
    public final Array<Piece> pieces = new Array<Piece>();
    public final float[] trajectoryX = new float[22];
    public final float[] trajectoryY = new float[22];

    public int trajectoryCount;
    public boolean aiming;
    public boolean birdInSling = true;

    private final World world;
    private final Array<Piece> doomed = new Array<Piece>();
    private final Vector2 pull = new Vector2();
    private final Vector2 camera = new Vector2(VIEW_W / 2f, VIEW_H / 2f);
    private final Vector2 cameraTarget = new Vector2();

    private Piece flying;
    private float armTime = 0.45f;
    private float settleTime;
    private float accumulator;

    public KnockoutWorld() {
        world = new World(new Vector2(0f, GRAVITY), true);
        world.setContactListener(this);
        build();
    }

    public float cameraX() {
        return camera.x;
    }

    public float cameraY() {
        return camera.y;
    }

    public float birdX() {
        if (flying != null) {
            return flying.body.getPosition().x * PPM;
        }
        return ANCHOR_X + pull.x;
    }

    public float birdY() {
        if (flying != null) {
            return flying.body.getPosition().y * PPM;
        }
        return ANCHOR_Y + pull.y;
    }

    public boolean birdInFlight() {
        return flying != null;
    }

    public boolean tryGrab(float worldX, float worldY) {
        if (!birdInSling || aiming || flying != null || !scoreboard.playing()) {
            return false;
        }
        float dx = worldX - birdX();
        float dy = worldY - birdY();
        if (dx * dx + dy * dy > 46f * 46f) {
            return false;
        }
        aiming = true;
        drag(worldX, worldY);
        return true;
    }

    public void drag(float worldX, float worldY) {
        if (!aiming) {
            return;
        }
        SlingshotMath.clampPull(pull, ANCHOR_X, ANCHOR_Y, worldX, worldY, MAX_PULL);
        plotTrajectory();
    }

    public void release() {
        if (!aiming) {
            return;
        }
        aiming = false;
        trajectoryCount = 0;
        if (pull.len() < MIN_PULL || !scoreboard.playing()) {
            pull.setZero();
            return;
        }
        Vector2 velocity = SlingshotMath.launchVelocity(pull.x, pull.y, MAX_PULL, MAX_SPEED);
        float x = birdX();
        float y = birdY();
        pull.setZero();
        birdInSling = false;
        scoreboard.launch();
        flying = spawnCircle(Piece.Kind.BIRD, x, y, BIRD_RADIUS, 4.2f, 0.35f, 0.28f, 0f);
        flying.body.setBullet(true);
        flying.body.setLinearVelocity(velocity);
        settleTime = 0f;
    }

    public void update(float delta) {
        float dt = Math.min(delta, 0.05f);
        if (armTime > 0f) {
            armTime -= dt;
        }
        accumulator += dt;
        while (accumulator >= 1f / 60f) {
            world.step(1f / 60f, 6, 2);
            accumulator -= 1f / 60f;
        }
        markOffscreenAndSettled(dt);
        sweep();
        followCamera(dt);
        if (aiming) {
            plotTrajectory();
        }
    }

    public void dispose() {
        world.dispose();
    }

    @Override
    public void beginContact(Contact contact) {
    }

    @Override
    public void endContact(Contact contact) {
    }

    @Override
    public void preSolve(Contact contact, Manifold oldManifold) {
    }

    @Override
    public void postSolve(Contact contact, ContactImpulse impulse) {
        if (armTime > 0f) {
            return;
        }
        float peak = 0f;
        float[] normals = impulse.getNormalImpulses();
        for (int i = 0; i < normals.length; i++) {
            if (normals[i] > peak) {
                peak = normals[i];
            }
        }
        if (peak < HIT_IMPULSE) {
            return;
        }
        hurt(contact.getFixtureA().getBody(), peak);
        hurt(contact.getFixtureB().getBody(), peak);
    }

    private void build() {
        ground();
        float base = GROUND_TOP + CRATE / 2f + 1f;
        float[] columns = {700f, 752f, 804f};
        for (int col = 0; col < columns.length; col++) {
            int stories = col == 1 ? 4 : 2;
            for (int row = 0; row < stories; row++) {
                spawnBox(columns[col], base + row * (CRATE + 1.5f), CRATE, CRATE, 0.7f, 0.62f, 0.04f, 6.5f);
            }
        }
        spawnCircle(Piece.Kind.TARGET, columns[0], base + 2f * (CRATE + 1.5f) + TARGET_RADIUS, TARGET_RADIUS, 0.45f, 0.35f, 0.2f, 2.4f);
        spawnCircle(Piece.Kind.TARGET, columns[2], base + 2f * (CRATE + 1.5f) + TARGET_RADIUS, TARGET_RADIUS, 0.45f, 0.35f, 0.2f, 2.4f);
        spawnCircle(Piece.Kind.TARGET, columns[1], base + 4f * (CRATE + 1.5f) + TARGET_RADIUS, TARGET_RADIUS, 0.45f, 0.35f, 0.2f, 2.2f);
        countPopulation();
        pull.setZero();
        birdInSling = true;
        aiming = false;
        flying = null;
        armTime = 0.45f;
        camera.set(VIEW_W / 2f, VIEW_H / 2f);
    }

    private void countPopulation() {
        int targets = 0;
        int blocks = 0;
        for (int i = 0; i < pieces.size; i++) {
            Piece piece = pieces.get(i);
            if (piece.kind == Piece.Kind.TARGET) {
                targets++;
            } else if (piece.kind == Piece.Kind.BLOCK) {
                blocks++;
            }
        }
        scoreboard.reset(targets, blocks);
    }

    private void ground() {
        BodyDef def = new BodyDef();
        def.type = BodyDef.BodyType.StaticBody;
        def.position.set(WORLD_W / 2f / PPM, (GROUND_TOP - 40f) / PPM);
        Body body = world.createBody(def);
        PolygonShape shape = new PolygonShape();
        shape.setAsBox((WORLD_W / 2f + 40f) / PPM, 40f / PPM);
        body.createFixture(shape, 0f);
        shape.dispose();
        pieces.add(new Piece(Piece.Kind.GROUND, body, WORLD_W, 80f, 1f));
    }

    private Piece spawnBox(float x, float y, float w, float h, float density, float friction, float restitution, float health) {
        BodyDef def = new BodyDef();
        def.type = BodyDef.BodyType.DynamicBody;
        def.position.set(x / PPM, y / PPM);
        def.angle = 0f;
        Body body = world.createBody(def);
        PolygonShape shape = new PolygonShape();
        shape.setAsBox((w / 2f) / PPM, (h / 2f) / PPM);
        FixtureDef fixture = new FixtureDef();
        fixture.shape = shape;
        fixture.density = density;
        fixture.friction = friction;
        fixture.restitution = restitution;
        body.createFixture(fixture);
        shape.dispose();
        Piece piece = new Piece(Piece.Kind.BLOCK, body, w, h, health);
        body.setUserData(piece);
        pieces.add(piece);
        return piece;
    }

    private Piece spawnCircle(Piece.Kind kind, float x, float y, float radius, float density, float friction, float restitution, float health) {
        BodyDef def = new BodyDef();
        def.type = BodyDef.BodyType.DynamicBody;
        def.position.set(x / PPM, y / PPM);
        Body body = world.createBody(def);
        CircleShape shape = new CircleShape();
        shape.setRadius(radius / PPM);
        FixtureDef fixture = new FixtureDef();
        fixture.shape = shape;
        fixture.density = density;
        fixture.friction = friction;
        fixture.restitution = restitution;
        body.createFixture(fixture);
        shape.dispose();
        Piece piece = new Piece(kind, body, radius * 2f, radius * 2f, health);
        body.setUserData(piece);
        pieces.add(piece);
        return piece;
    }

    private void hurt(Body body, float impulse) {
        Object data = body.getUserData();
        if (!(data instanceof Piece)) {
            return;
        }
        Piece piece = (Piece) data;
        if (piece.dead || piece.kind == Piece.Kind.GROUND || piece.kind == Piece.Kind.BIRD) {
            return;
        }
        piece.health -= impulse * 0.62f;
        if (piece.health <= 0f) {
            piece.dead = true;
        }
    }

    private void markOffscreenAndSettled(float dt) {
        for (int i = 0; i < pieces.size; i++) {
            Piece piece = pieces.get(i);
            if (piece.dead || piece.kind == Piece.Kind.GROUND) {
                continue;
            }
            float x = piece.body.getPosition().x * PPM;
            float y = piece.body.getPosition().y * PPM;
            if (x < -70f || x > WORLD_W + 70f || y < -30f || y > WORLD_H + 40f) {
                piece.dead = true;
            }
        }
        if (flying == null || flying.dead) {
            return;
        }
        Vector2 speed = flying.body.getLinearVelocity();
        if (speed.len() < 0.55f) {
            settleTime += dt;
            if (settleTime > 0.7f) {
                flying.dead = true;
            }
        } else {
            settleTime = 0f;
        }
    }

    private void sweep() {
        doomed.clear();
        for (int i = 0; i < pieces.size; i++) {
            Piece piece = pieces.get(i);
            if (piece.dead && piece.kind != Piece.Kind.GROUND) {
                doomed.add(piece);
            }
        }
        boolean birdRemoved = false;
        for (int i = 0; i < doomed.size; i++) {
            Piece piece = doomed.get(i);
            if (piece.kind != Piece.Kind.BIRD) {
                remove(piece);
            }
        }
        for (int i = 0; i < doomed.size; i++) {
            Piece piece = doomed.get(i);
            if (piece.kind == Piece.Kind.BIRD) {
                remove(piece);
                birdRemoved = true;
            }
        }
        scoreboard.resolve();
        if (birdRemoved) {
            flying = null;
            settleTime = 0f;
            scoreboard.shotFinished();
            if (scoreboard.playing() && scoreboard.shotsLeft > 0) {
                birdInSling = true;
                pull.setZero();
            }
        }
    }

    private void remove(Piece piece) {
        if (piece.kind == Piece.Kind.BLOCK) {
            scoreboard.blockDestroyed();
        } else if (piece.kind == Piece.Kind.TARGET) {
            scoreboard.targetDestroyed();
        }
        pieces.removeValue(piece, true);
        world.destroyBody(piece.body);
    }

    private void followCamera(float dt) {
        float desiredX = VIEW_W / 2f;
        float desiredY = VIEW_H / 2f;
        if (flying != null && !flying.dead) {
            float birdPixelX = flying.body.getPosition().x * PPM;
            float birdPixelY = flying.body.getPosition().y * PPM;
            desiredX = birdPixelX;
            desiredY = MathUtils.clamp(birdPixelY, VIEW_H * 0.42f, WORLD_H - VIEW_H * 0.35f);
        }
        desiredX = MathUtils.clamp(desiredX, VIEW_W / 2f, WORLD_W - VIEW_W / 2f);
        desiredY = MathUtils.clamp(desiredY, VIEW_H / 2f, Math.max(VIEW_H / 2f, WORLD_H - VIEW_H / 2f));
        cameraTarget.set(desiredX, desiredY);
        float blend = 1f - (float) Math.exp(-dt * 3.2f);
        camera.x += (cameraTarget.x - camera.x) * blend;
        camera.y += (cameraTarget.y - camera.y) * blend;
    }

    private void plotTrajectory() {
        Vector2 velocity = SlingshotMath.launchVelocity(pull.x, pull.y, MAX_PULL, MAX_SPEED);
        float x = birdX() / PPM;
        float y = birdY() / PPM;
        trajectoryCount = 0;
        for (int i = 1; i <= trajectoryX.length; i++) {
            float t = i * 0.065f;
            float px = (x + velocity.x * t) * PPM;
            float py = (y + velocity.y * t + 0.5f * GRAVITY * t * t) * PPM;
            if (py < GROUND_TOP + 6f) {
                break;
            }
            trajectoryX[trajectoryCount] = px;
            trajectoryY[trajectoryCount] = py;
            trajectoryCount++;
        }
    }
}
