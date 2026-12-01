package fr.neatmonster.nocheatplus;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Method;
import java.util.List;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.VoxelShape;
import org.junit.Test;

import fr.neatmonster.nocheatplus.checks.moving.MovingListener;
import fr.neatmonster.nocheatplus.compat.Folia;

/** Pearl landing column reader: in-world VOID_AIR (Fox: other worker / unloaded) counts as solid. */
public class TestPearlVoidAir {

    private static final double E = 1.0E-9;

    private static Block block(final Material type, final boolean full) {
        final Block block = mock(Block.class);
        when(block.getType()).thenReturn(type);
        final VoxelShape shape = mock(VoxelShape.class);
        when(shape.getBoundingBoxes()).thenReturn(full ? List.of(new BoundingBox(0, 0, 0, 1, 1, 1)) : List.of());
        when(block.getCollisionShape()).thenReturn(shape);
        return block;
    }

    /** Stone below floorY, air above; column voidX is VOID_AIR at every y; outside [min, max) is VOID_AIR too. */
    private static World world(final int minHeight, final int maxHeight, final int floorY, final Integer voidX) {
        final World world = mock(World.class);
        when(world.isChunkLoaded(anyInt(), anyInt())).thenReturn(true);
        when(world.getMinHeight()).thenReturn(minHeight);
        when(world.getMaxHeight()).thenReturn(maxHeight);
        when(world.getBlockAt(anyInt(), anyInt(), anyInt())).thenAnswer(inv -> {
            final int x = inv.getArgument(0), y = inv.getArgument(1);
            if (y < minHeight || y >= maxHeight || voidX != null && x == voidX) return block(Material.VOID_AIR, false);
            return y < floorY ? block(Material.STONE, true) : block(Material.AIR, false);
        });
        return world;
    }

    private static Location land(final World world, final Location to, final Integer foreignX) throws Exception {
        final Method m = MovingListener.class.getDeclaredMethod("pearlLanding", Location.class);
        m.setAccessible(true);
        try (var folia = mockStatic(Folia.class)) {
            folia.when(Folia::isFoliaServer).thenReturn(true);
            folia.when(() -> Folia.isOwnedByCurrentRegion(any(Location.class)))
                    .thenAnswer(inv -> foreignX == null || ((Location) inv.getArgument(0)).getBlockX() != foreignX);
            return (Location) m.invoke(null, to);
        }
    }

    @Test
    public void voidAirColumnInsideBuildHeightIsSolidLikeAForeignColumn() throws Exception {
        // Pearl 0.15 from the column at x 1: Fox reports it loaded and owned, but it reads VOID_AIR.
        final World voidWorld = world(-64, 320, 64, 1);
        final Location viaVoid = land(voidWorld, new Location(voidWorld, 0.85, 64.0, 0.5), null);
        assertArrayEquals(new double[] {1 - 0.6F / 2.0, 64.0, 0.5}, new double[] {viaVoid.getX(), viaVoid.getY(), viaVoid.getZ()}, E);
        // Same column reported as another region's: exactly the same landing.
        final World foreignWorld = world(-64, 320, 64, null);
        final Location viaForeign = land(foreignWorld, new Location(foreignWorld, 0.85, 64.0, 0.5), 1);
        assertArrayEquals(new double[] {viaForeign.getX(), viaForeign.getY(), viaForeign.getZ()},
                new double[] {viaVoid.getX(), viaVoid.getY(), viaVoid.getZ()}, E);
    }

    @Test
    public void hitInsideVoidAirColumnIsCancelledLikeAForeignColumn() throws Exception {
        final World voidWorld = world(-64, 320, 64, 1);
        assertNull(land(voidWorld, new Location(voidWorld, 1.5, 64.5, 0.5), null));
        final World foreignWorld = world(-64, 320, 64, null);
        assertNull(land(foreignWorld, new Location(foreignWorld, 1.5, 64.5, 0.5), 1));
    }

    @Test
    public void voidAirBelowMinHeightStaysEmpty() throws Exception {
        // Floor block at y 0 (min height); the scan reaches y -2, which is real void.
        final World world = world(0, 256, 1, null);
        final Location to = new Location(world, 0.5, 1.0, 0.5);
        assertSame(to, land(world, to, null));
    }

    @Test
    public void voidAirAboveMaxHeightStaysEmpty() throws Exception {
        // Standing on the top block (y 255); the scan reaches y 259, above the build limit.
        final World world = world(0, 256, 256, null);
        final Location to = new Location(world, 0.5, 256.0, 0.5);
        assertSame(to, land(world, to, null));
    }
}
