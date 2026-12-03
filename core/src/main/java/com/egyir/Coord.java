package com.egyir;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * Small 2D vector used by the class project. Moved out of {@link Egyir} unchanged.
 */
public class Coord {
    float x, y;

    public static Coord polar(double r, double theta) {
        return new Coord((float) Math.cos(theta) * r, (float) Math.sin(theta) * r);
    }

    public Coord(double x, double y) {
        this.x = (float) x;
        this.y = (float) y;
    }

    public Coord rotated(double angle) {
        // Return a rotated vector by making a new one with the same radius
        // and adding the angles.
        return Coord.polar(radius(), angle + theta());
    }

    public float theta_deg() {
        return (float) (theta() / (Math.PI * 2) * 360);
    }

    public Coord theta_deg(double t) {
        return theta((t / 360) * Math.PI * 2);
    }

    public float theta() {
        return (float) Math.atan2(y, x);
    }

    public Coord theta(double t) {
        return polar(radius(), t);
    }

    public float radius() {
        return (float) Math.sqrt(x * x + y * y);
    }

    public Coord radius(double r) {
        return polar(r, theta());
    }

    public Coord plus(Coord o) {
        return new Coord(x + o.x, y + o.y);
    }

    public Coord minus(Coord o) {
        return new Coord(x - o.x, y - o.y);
    }

    public Coord times(Coord o) {
        return new Coord(x * o.x, y * o.y);
    }

    public Coord times(double d) {
        return times(new Coord(d, d));
    }

    public Coord position(TextureRegion s) {
        s.setRegionX((int) x);
        s.setRegionY((int) y);
        return this;
    }

    public Coord rotation(TextureRegion s) {
        return this;
    }

    public String toString() {
        return "(" + x + "," + y + ")";
    }
}
