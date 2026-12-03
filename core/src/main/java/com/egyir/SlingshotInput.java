package com.egyir;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;

/**
 * Mouse-button release handler. A release marks the shot as fired.
 * Dragging itself is read in {@link ControllerLogic} and in {@link Egyir#render()}.
 */
public class SlingshotInput extends InputAdapter {

    private final Egyir game;

    public SlingshotInput(Egyir game) {
        this.game = game;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        game.mouse_pos = new Coord(Gdx.input.getX(), Gdx.graphics.getHeight() - Gdx.input.getY());

        System.out.println("Touch Up");

        final Vector2 currentPosition = new Vector2();

        currentPosition.set(Gdx.input.getX(), Gdx.graphics.getHeight() - Gdx.input.getY());

        game.isFired = true;

        if (button == 0) {
            System.out.println("Button 1");
        } else if (button == 2) {
            System.out.println("Button 2");
        }

        return false;
    }
}
