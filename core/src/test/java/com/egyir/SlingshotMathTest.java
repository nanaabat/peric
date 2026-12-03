package com.egyir;

import com.badlogic.gdx.math.Vector2;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SlingshotMathTest {

    @Test
    void pullIsClampedToTheMaxRadius() {
        Vector2 pull = new Vector2();
        SlingshotMath.clampPull(pull, 100f, 200f, 100f - 300f, 200f, 120f);
        assertEquals(-120f, pull.x, 0.01f);
        assertEquals(0f, pull.y, 0.01f);
    }

    @Test
    void launchIsOppositeThePullAndScalesWithDistance() {
        Vector2 velocity = SlingshotMath.launchVelocity(-60f, 0f, 120f, 20f);
        assertEquals(10f, velocity.x, 0.001f);
        assertEquals(0f, velocity.y, 0.001f);

        Vector2 full = SlingshotMath.launchVelocity(0f, -120f, 120f, 20f);
        assertEquals(0f, full.x, 0.001f);
        assertTrue(full.y > 19f);
    }
}
