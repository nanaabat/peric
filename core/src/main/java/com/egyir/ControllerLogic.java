package com.egyir;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;

/**
 * Tracks a mouse drag relative to the slingshot anchor passed to the constructor.
 */
public class ControllerLogic {

    boolean wasPressed;
    Controller controller;

    final Vector2 pressedPosition = new Vector2();
    final Vector2 currentPosition = new Vector2();
    final Vector2 tmp = new Vector2();

    public ControllerLogic(Controller controller, Vector2 slingshotPosition) {
        this.controller = controller;
        wasPressed = false;
        this.pressedPosition.set(slingshotPosition);
    }

    public void update(float delta) {
        if (Gdx.input.isTouched()) {
            if (!wasPressed) {
                wasPressed = true;
                controller.charging = true;
            }

            currentPosition.set(Gdx.input.getX(), Gdx.graphics.getHeight() - Gdx.input.getY());

            tmp.set(currentPosition).sub(pressedPosition);

            controller.angle = tmp.angle();
            controller.power = tmp.len();
        } else {
            if (wasPressed) {
                controller.charging = false;
                wasPressed = false;
            }
        }
    }
}
