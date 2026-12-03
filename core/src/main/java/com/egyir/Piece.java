package com.egyir;

import com.badlogic.gdx.physics.box2d.Body;

/** One Box2D body the level can draw, damage, and remove. */
public final class Piece {

    public enum Kind {
        BIRD, BLOCK, TARGET, GROUND
    }

    public final Kind kind;
    public final Body body;
    public final float width;
    public final float height;
    public float health;
    public boolean dead;

    public Piece(Kind kind, Body body, float width, float height, float health) {
        this.kind = kind;
        this.body = body;
        this.width = width;
        this.height = height;
        this.health = health;
    }
}
