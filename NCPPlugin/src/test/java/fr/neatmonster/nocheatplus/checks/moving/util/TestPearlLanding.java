package fr.neatmonster.nocheatplus.checks.moving.util;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Test;

public class TestPearlLanding {

    // Vanilla player dimensions are floats.
    private static final double HW = 0.6F / 2.0, H = 1.8F, CRAWL = 0.6F, E = 1.0E-9;
    private static final double[] FLOOR = {-5, -1, -5, 5, 0, 5};

    private static double[] land(final double x, final double y, final double z, final double[]... boxes) {
        return MovingUtil.pearlLanding(x, y, z, List.of(boxes));
    }

    @Test
    public void freeTargetIsKept() {
        assertArrayEquals(new double[] {0.5, 0.0, 0.5}, land(0.5, 0.0, 0.5, FLOOR, new double[] {1, 0, -5, 2, 2, 5}), E);
    }

    @Test
    public void pearlPhaseLandsFlushInFrontOfWall() {
        // THM Phase: steep throw lands 0.13 into the wall.
        assertArrayEquals(new double[] {1 - HW, 0.0, 0.5}, land(0.87, 0.0, 0.5, FLOOR, new double[] {1, 0, -5, 2, 2, 5}), E);
    }

    @Test
    public void neverPushedThroughThinPane() {
        final double[] pane = {0.4375, 0, -5, 0.5625, 2, 5};
        assertEquals(0.4375 - HW, land(0.4, 0.0, 0.5, FLOOR, pane)[0], E);
        assertEquals(0.5625 + HW, land(0.6, 0.0, 0.5, FLOOR, pane)[0], E);
    }

    @Test
    public void cornerClipResolvesOnOneAxis() {
        final double[] at = land(0.9, 0.0, 0.9, FLOOR, new double[] {1, 0, 1, 2, 2, 2});
        assertTrue(Math.abs(at[0] - (1 - HW)) < E ^ Math.abs(at[2] - (1 - HW)) < E);
    }

    @Test
    public void ceilingLowersTheBox() {
        assertArrayEquals(new double[] {0.5, 1.5 - H, 0.5}, land(0.5, 0.2, 0.5, new double[] {-5, 1.5, -5, 5, 2.5, 5}), E);
    }

    private static final double[][] COLUMN = {
            {-1, -5, -1, 0, 5, 2}, {1, -5, -1, 2, 5, 2}, {0, -5, -1, 1, 5, 0}, {0, -5, 1, 1, 5, 2}};

    private static double[] landIn(final double x, final double y, final double z, final double[]... inner) {
        final double[][] all = java.util.Arrays.copyOf(COLUMN, COLUMN.length + inner.length);
        System.arraycopy(inner, 0, all, COLUMN.length, inner.length);
        return land(x, y, z, all);
    }

    @Test
    public void tightStasisChamberLandsCrawling() {
        // 1x1 water column, soul sand below, closed top trapdoor 0.94 above it.
        assertArrayEquals(new double[] {0.5, 1.2, 0.5},
                landIn(0.5, 1.2, 0.5, new double[] {0, 0, 0, 1, 0.875, 1}, new double[] {0, 1.8125, 0, 1, 2, 1}), E);
    }

    @Test
    public void blockPlacedIntoPearlLandsOnTop() {
        // Stasis trigger: stone placed where the pearl floats, open column above.
        assertArrayEquals(new double[] {0.5, 1.0, 0.5}, landIn(0.5, 0.07, 0.5, new double[] {0, 0, 0, 1, 1, 1}), E);
    }

    @Test
    public void noRoomEvenCrawlingHasNoSpot() {
        // Pearl in a 0.5 high slit.
        assertNull(landIn(0.5, 1.2, 0.5, new double[] {0, 0, 0, 1, 1, 1}, new double[] {0, 1.5, 0, 1, 2.5, 1}));
    }

    @Test
    public void placedBlockUnderCeilingHasNoSpot() {
        // Lifting stops on the placed block; the ceiling right above leaves no room, so no skip upwards.
        assertNull(landIn(0.5, 0.5, 0.5, new double[] {0, 0, 0, 1, 1, 1}, new double[] {0, 1, 0, 1, 2, 1}));
    }

    private static final double[] FULL = {0, 0, 0, 1, 1, 1};

    /** Open world with a stone floor below y 0; columns at unreadableX can't be read. */
    private static double[] landNearUnreadable(final double x, final double y, final double z, final int unreadableX,
            final boolean throwInsteadOfNull) {
        return MovingUtil.pearlLanding(x, y, z, MovingUtil.pearlCollisionBoxes(x, y, z, (bx, by, bz) -> {
            if (bx == unreadableX) {
                if (throwInsteadOfNull) throw new IllegalStateException("not owned");
                return null;
            }
            return by < 0 ? List.of(FULL) : List.of();
        }));
    }

    @Test
    public void unreadableNeighbourColumnCountsAsSolid() {
        // Pearl 0.15 from a column of another region: the landing keeps the full box out of it.
        assertArrayEquals(new double[] {1 - HW, 0.0, 0.5}, landNearUnreadable(0.85, 0.0, 0.5, 1, false), E);
        assertArrayEquals(new double[] {1 - HW, 0.0, 0.5}, landNearUnreadable(0.85, 0.0, 0.5, 1, true), E);
    }

    @Test
    public void readableColumnNextToUnreadableStaysUsable() {
        assertArrayEquals(new double[] {0.5, 0.0, 0.5}, landNearUnreadable(0.5, 0.0, 0.5, 1, false), E);
    }

    @Test
    public void fenceBelowTheLowestFeetLayerIsScanned() {
        // Fence at y 62 reaches 63.5; standing under the y 65 ceiling (feet 63.2) would overlap it.
        final double[] at = MovingUtil.pearlLanding(0.5, 64.9, 0.5, MovingUtil.pearlCollisionBoxes(0.5, 64.9, 0.5,
                (bx, by, bz) -> by == 62 ? List.of(new double[] {0, 0, 0, 1, 1.5, 1}) : by == 65 ? List.of(FULL) : List.of()));
        assertArrayEquals(new double[] {0.5, 65 - CRAWL, 0.5}, at, E);
    }

    @Test
    public void hitInsideUnreadableColumnCannotClimbIt() {
        // Lifting from an unknown block only reaches the next unknown block, so nothing fits.
        assertNull(landNearUnreadable(1.5, 0.5, 0.5, 1, false));
    }
}
