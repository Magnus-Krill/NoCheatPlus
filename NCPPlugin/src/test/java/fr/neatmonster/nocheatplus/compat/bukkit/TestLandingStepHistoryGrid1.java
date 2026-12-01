package fr.neatmonster.nocheatplus.compat.bukkit;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** One slice of {@link TestLandingStepFidelity#historyGrid}; the slices run in parallel forks. */
public class TestLandingStepHistoryGrid1 {
    private final TestLandingStepFidelity grid = new TestLandingStepFidelity();

    @Before
    public void setup() throws Exception {
        grid.setup();
    }

    @After
    public void cleanup() {
        grid.cleanup();
    }

    @Test
    public void historyGrid() {
        grid.historyGrid(false, 0.25, 0.3, 0.35);
    }
}
