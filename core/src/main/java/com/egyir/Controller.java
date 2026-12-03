package com.egyir;

/**
 * Drag state filled in by {@link ControllerLogic} and by the arrow keys.
 * The launch vector in {@link Egyir#render()} is computed again from the
 * pointer, using {@code ValueX} and {@code ValueY}, which is what the class
 * project did.
 */
public class Controller {

    public float power = 50f;
    public float angle = 0f;
    public boolean charging = false;

    public boolean fixedHorizontalDistance = true;
}
