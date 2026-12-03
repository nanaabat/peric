package com.egyir;

import com.badlogic.gdx.math.Vector2;

/**
 * Projectile equation from the class project:
 * x = vx * t + x0, y = 0.5 * g * t^2 + vy * t + y0.
 * The live shot uses {@link Egyir}'s copy of this formula, because that is
 * what the original {@code render} method called. This class is the same
 * equation, kept so the helper can be used on its own.
 */
public class ProjectileEquation {

    public float gravity;
    public Vector2 startVelocity = new Vector2();
    public Vector2 startPoint = new Vector2();

    public float getX(float t) {
        return startVelocity.x * t + startPoint.x;
    }

    public float getY(float t) {
        return 0.5f * gravity * t * t + startVelocity.y * t + startPoint.y;
    }

    public float getTForGivenX(float x) {
        return (x - startPoint.x) / (startVelocity.x);
    }
}
