/*
 * This program is free software: you can redistribute it and/or modify
 *   it under the terms of the GNU General Public License as published by
 *   the Free Software Foundation, either version 3 of the License, or
 *   (at your option) any later version.
 *
 *   This program is distributed in the hope that it will be useful,
 *   but WITHOUT ANY WARRANTY; without even the implied warranty of
 *   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *   GNU General Public License for more details.
 *
 *   You should have received a copy of the GNU General Public License
 *   along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package fr.neatmonster.nocheatplus.checks.blockinteract;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import fr.neatmonster.nocheatplus.actions.ParameterName;
import fr.neatmonster.nocheatplus.checks.Check;
import fr.neatmonster.nocheatplus.checks.CheckType;
import fr.neatmonster.nocheatplus.checks.ViolationData;
import fr.neatmonster.nocheatplus.utilities.location.TrigUtil;

/**
 * The Reach check will find out if a player interacts with something that's too far away.
 */
public class Reach extends Check {

    /** Legacy limit to the block middle in creative mode. */
    private static final double CREATIVE_DISTANCE = 5.6D;

    /** Legacy limit to the block middle in survival mode. */
    private static final double SURVIVAL_DISTANCE = 5.2D;

    /** Missing from the 1.19.4 compile API, present on every supported server. Includes the creative bonus. */
    private static final Attribute BLOCK_INTERACTION_RANGE = blockInteractionRange();

    private static Attribute blockInteractionRange() {
        try {
            return (Attribute) Attribute.class.getField("BLOCK_INTERACTION_RANGE").get(null);
        }
        catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Attribute BLOCK_INTERACTION_RANGE needs Minecraft 1.21.3+", e);
        }
    }

    /**
     * How far the eye is beyond the allowed block reach, positive means too far.
     * Shared by the block break, place and interact reach checks.
     *
     * @param leniency
     *            Added to the range in block side mode, for the server eye position differing from the client's.
     */
    public static double getDistanceOverLimit(final Player player, final double eyeX, final double eyeY,
            final double eyeZ, final Block block, final boolean blockSide, final double leniency) {
        if (blockSide) {
            // Toggle: checks.blockbreak/blockinteract/blockplace.reach.blockside
            // Vanilla clients pick blocks up to block_interaction_range from the eye to the hit point, and the
            // server measures to the nearest point of the block cell (Player#isWithinBlockInteractionRange).
            return TrigUtil.distanceToBlockBox(eyeX, eyeY, eyeZ, block.getX(), block.getY(), block.getZ())
                    - player.getAttribute(BLOCK_INTERACTION_RANGE).getValue() - leniency;
        }
        final double limit = player.getGameMode() == GameMode.CREATIVE ? CREATIVE_DISTANCE : SURVIVAL_DISTANCE;
        return TrigUtil.distance(eyeX, eyeY, eyeZ, 0.5 + block.getX(), 0.5 + block.getY(), 0.5 + block.getZ()) - limit;
    }

    /**
     * Instantiates a new reach check.
     */
    public Reach() {
        super(CheckType.BLOCKINTERACT_REACH);
    }

    /**
     * Checks a player.
     * 
     * @param player
     *            the player
     * @param blockLocation
     *            the location
     * @return true, if successful
     */
    public boolean check(final Player player, final Location loc, final double eyeHeight, final Block block, 
            final BlockInteractData data, final BlockInteractConfig cc) {

        boolean cancel = false;

        // TODO: On failure loop through flying queue, and do set not working entries to null (!).
        final double distance = getDistanceOverLimit(player, loc.getX(), loc.getY() + eyeHeight, loc.getZ(), block, cc.reachBlockSide, cc.reachLeniency);

        if (distance > 0) {
            // They failed, increment violation level.
            data.reachVL += distance;

            // Remember how much further than allowed he tried to reach for logging, if necessary.
            data.reachDistance = distance;

            // Execute whatever actions are associated with this check and the violation level and find out if we should
            // cancel the event.
            final ViolationData vd = new ViolationData(this, player, data.reachVL, distance, cc.reachActions);
            vd.setParameter(ParameterName.REACH_DISTANCE, String.valueOf(Math.round(data.reachDistance)));
            cancel = executeActions(vd).willCancel();
        } else {
            // Player passed the check, reward them.
            data.reachVL *= 0.9D;
            data.addPassedCheck(this.type);
        }
        return cancel;
    }

}
