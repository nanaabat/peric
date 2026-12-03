package com.egyir;

import com.badlogic.gdx.math.Vector2;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProjectileEquationTest {

    @Test
    void followsTheProjectileEquation() {
        ProjectileEquation equation = new ProjectileEquation();
        equation.gravity = -10f;
        equation.startPoint.set(5f, 7f);
        equation.startVelocity.set(3f, 4f);

        assertEquals(11f, equation.getX(2f), 0.0001f);
        assertEquals(0.5f * -10f * 4f + 8f + 7f, equation.getY(2f), 0.0001f);
        assertEquals(2f, equation.getTForGivenX(11f), 0.0001f);
    }

    @Test
    void gameCopyMatchesWhenGravityIsUnset() {
        // Egyir.gravity3 is never assigned, so the live shot's vertical term is vy * t.
        Egyir game = new Egyir();
        game.startVelocity = new Vector2(-30f, 12f);
        game.startPoint = new Vector2();

        assertEquals(-30f * 0.5f, game.getX(0.5f), 0.0001f);
        assertEquals(12f * 0.5f, game.getY(0.5f), 0.0001f);
        assertEquals(0f, game.gravity3, 0.0001f);
    }

    @Test
    void coordAddsAndRotates() {
        Coord sum = new Coord(3, 4).plus(new Coord(1, -2));
        assertEquals(4f, sum.x, 0.0001f);
        assertEquals(2f, sum.y, 0.0001f);
        assertEquals(5f, new Coord(3, 4).radius(), 0.0001f);
    }
}
