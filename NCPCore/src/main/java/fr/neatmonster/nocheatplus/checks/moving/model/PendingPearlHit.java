package fr.neatmonster.nocheatplus.checks.moving.model;

import java.util.concurrent.atomic.AtomicReference;

import org.bukkit.Location;

/**
 * Folia pearl hit point the player still has to be moved out of. Stored on the
 * pearl's region thread, consumed and cleared on the player's. Hit and clear
 * generation change together, so a hit computed before a clear is never published.
 */
public final class PendingPearlHit {

    private record State(Location hit, long generation) {}

    private final AtomicReference<State> state = new AtomicReference<>(new State(null, 0L));

    /** Read before computing a hit and pass it to {@link #store}. */
    public long generation() {
        return state.get().generation();
    }

    /** Stores a hit computed at the given generation, unless a clear ran meanwhile. */
    public void store(final Location hit, final long generation) {
        state.updateAndGet(s -> s.generation() == generation ? new State(hit, generation) : s);
    }

    public Location get() {
        return state.get().hit();
    }

    /**
     * Consumes the given hit. False if it was cleared. A newer hit stored
     * meanwhile is kept, and the move from the older hit point still counts.
     */
    public boolean consume(final Location expected) {
        while (true) {
            final State s = state.get();
            if (s.hit() == null) return false;
            if (s.hit() != expected || state.compareAndSet(s, new State(null, s.generation()))) return true;
        }
    }

    /** Leave, teleport, world change. */
    public void clear() {
        state.updateAndGet(s -> new State(null, s.generation() + 1));
    }
}
