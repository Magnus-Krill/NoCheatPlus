package fr.neatmonster.nocheatplus.test;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import fr.neatmonster.nocheatplus.utilities.location.TrigUtil;

public class TestBlockReachDistance {

    @Test
    public void testInsideIsZero() {
        assertEquals(0.0, TrigUtil.distanceToBlockBox(3.5, 4.0, 5.99, 3, 4, 5), 0.0);
    }

    @Test
    public void testFaceCountsNotMiddle() {
        // Eye 4.5 in front of the face, 5.0 from the middle.
        assertEquals(4.5, TrigUtil.distanceToBlockBox(0.5, 0.5, -4.5, 0, 0, 0), 1e-9);
    }

    @Test
    public void testCornerCountsNotMiddle() {
        // Diagonal to the corner (1, 1, 1): corner 4.5 away, middle about 5.37 away (old check flagged this).
        final double d = 4.5 / Math.sqrt(3.0);
        assertEquals(4.5, TrigUtil.distanceToBlockBox(1 + d, 1 + d, 1 + d, 0, 0, 0), 1e-9);
    }

    @Test
    public void testNegativeCoordinates() {
        // Block -3 spans [-3, -2]; eye 2 below its bottom face.
        assertEquals(2.0, TrigUtil.distanceToBlockBox(-2.5, -5.0, -2.5, -3, -3, -3), 1e-9);
    }
}
