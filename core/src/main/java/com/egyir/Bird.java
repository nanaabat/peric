package com.egyir;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * Bird body from the class project. The drawn bird is an animated
 * {@link TextureRegion}; this object is still constructed with the game,
 * the same way the original field {@code Bird b = new Bird()} was.
 */
public class Bird extends TextureRegion {

    Coord position = new Coord(0, 0);
    Coord velocity = new Coord(8, 8);
    Coord acceleration = new Coord(0, -0.1f);

    boolean tick() {
        position = position.plus(velocity);
        velocity = velocity.plus(acceleration);
        return true;
    }
}
