package fr.neatmonster.nocheatplus.checks.moving.vehicle;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TestBoatVerticalClip {

    private static final double MAX = 1.0;

    private static boolean clip(final double y, final double lastY, final double secondLastY) {
        return VehicleEnvelope.isBoatVerticalClip(y, lastY, secondLastY, MAX);
    }

    @Test
    public void boatFlyWithinLimitIsAllowed() {
        assertFalse(clip(1.0, 0.0, 0.0));
        assertFalse(clip(-1.0, 0.0, 0.0));
        assertFalse(clip(-1.0, 1.0, 1.0));
    }

    @Test
    public void verticalTeleportIsRejected() {
        // BoatUAV: 5 blocks per move from a hover, then reversing straight into a 5 block dive.
        assertTrue(clip(5.0, 0.0, 0.0));
        assertTrue(clip(5.0, 5.0, 5.0));
        assertTrue(clip(-5.0, 5.0, 5.0));
        assertTrue(clip(-5.0, 0.0, 0.0));
    }

    @Test
    public void gravityFallKeepsAccelerating() {
        double y = 0.0;
        double lastY = 0.0;
        for (int tick = 0; tick < 120; tick++) {
            final double next = y - 0.04;
            assertFalse("tick " + tick, clip(next, y, lastY));
            lastY = y;
            y = next;
        }
        assertTrue(clip(y - 0.2, y, lastY));
    }

    @Test
    public void slimeBounceDecaysLikeGravity() {
        // Short landing move, then a bounce at 0.8 of the fall speed.
        assertFalse(clip(1.6, -0.1, -2.0));
        assertFalse(clip(1.56, 1.6, -0.1));
        assertTrue(clip(1.6, 1.6, -0.1));
        // Reversing a fast ascent into a fast dive is not physics.
        assertTrue(clip(-1.6, 1.6, 1.6));
    }
}
