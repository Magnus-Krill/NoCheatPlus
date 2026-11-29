package fr.neatmonster.nocheatplus.checks.moving.model;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.bukkit.Location;
import org.junit.Test;

public class TestPendingPearlHit {

    private final Location a = new Location(null, 0.5, 64, 0.5), b = new Location(null, 5.5, 64, 0.5);

    @Test
    public void storedHitIsConsumedOnce() {
        final PendingPearlHit pending = new PendingPearlHit();
        pending.store(a, pending.generation());
        assertSame(a, pending.get());
        assertTrue(pending.consume(a));
        assertNull(pending.get());
    }

    @Test
    public void clearWhileComputingTakesTheLateHitBack() {
        // Leave or teleport on the player's thread between reading the generation and storing.
        final PendingPearlHit pending = new PendingPearlHit();
        final long generation = pending.generation();
        pending.clear();
        pending.store(a, generation);
        assertNull(pending.get());
    }

    @Test
    public void staleStoreKeepsANewerHit() {
        // Hit A computed before a clear, hit B after it: the late A must neither replace nor delete B.
        final PendingPearlHit pending = new PendingPearlHit();
        final long before = pending.generation();
        pending.clear();
        pending.store(b, pending.generation());
        pending.store(a, before);
        assertSame(b, pending.get());
    }

    @Test
    public void clearedHitIsNotConsumed() {
        final PendingPearlHit pending = new PendingPearlHit();
        pending.store(a, pending.generation());
        pending.clear();
        assertFalse(pending.consume(a));
    }

    @Test
    public void newerHitSurvivesTheOlderMove() {
        final PendingPearlHit pending = new PendingPearlHit();
        pending.store(a, pending.generation());
        pending.store(b, pending.generation());
        assertTrue(pending.consume(a));
        assertSame(b, pending.get());
    }
}
