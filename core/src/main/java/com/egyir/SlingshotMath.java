package com.egyir;

import com.badlogic.gdx.math.Vector2;

/**
 * Pull and launch math shared by the desktop and browser builds.
 * The pull vector is the bird's offset from the anchor, in pixels.
 * Launch speed grows with that distance, and the direction is opposite the pull.
 */
public final class SlingshotMath {

    private SlingshotMath() {
    }

    public static void clampPull(Vector2 out, float anchorX, float anchorY, float touchX, float touchY, float maxPull) {
        out.set(touchX - anchorX, touchY - anchorY);
        float reach = out.len();
        if (reach > maxPull && reach > 0f) {
            out.scl(maxPull / reach);
        }
    }

    public static Vector2 launchVelocity(float pullX, float pullY, float maxPull, float maxSpeed) {
        float dist = (float) Math.sqrt(pullX * pullX + pullY * pullY);
        Vector2 velocity = new Vector2(-pullX, -pullY);
        if (dist < 0.001f || maxPull <= 0f) {
            return velocity.setZero();
        }
        float fraction = Math.min(dist / maxPull, 1f);
        return velocity.nor().scl(fraction * maxSpeed);
    }
}
