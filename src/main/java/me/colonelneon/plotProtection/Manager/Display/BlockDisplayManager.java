package me.colonelneon.plotProtection.Manager.Display;

import me.colonelneon.plotProtection.Listener.PlayerInteractionListener;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Transformation;
import org.joml.Vector3f;

import java.util.*;

public class BlockDisplayManager {
    private final Plugin plugin;

    private final Map<UUID, List<UUID>> displaysByOwner = new HashMap<>();

    public BlockDisplayManager(Plugin plugin) {
        this.plugin = plugin;
    }
    private int getYForDisplay(World world, int x, int z) {
        int y = world.getHighestBlockYAt(x,z);
        return y + 1;
    }

    public void showRectangleBorder(Player owner, Location pos1, Location pos2, Material material) {
        validateSameWorld(pos1, pos2);

        clear(owner);

        World world = pos1.getWorld();
        BlockData data = material.createBlockData();

        int minX = Math.min(pos1.getBlockX(), pos2.getBlockX());
        int maxX = Math.max(pos1.getBlockX(), pos2.getBlockX());
        int minZ = Math.min(pos1.getBlockZ(), pos2.getBlockZ());
        int maxZ = Math.max(pos1.getBlockZ(), pos2.getBlockZ());

        List<UUID> spawned = new ArrayList<>();

        for (int x = minX; x <= maxX; x++) {
            int y1 = getYForDisplay(world, x, minZ);
            spawned.add(spawnDisplay(world, x, y1, minZ, data).getUniqueId());
            int y2 = getYForDisplay(world, x, maxZ);
            spawned.add(spawnDisplay(world, x, y2, maxZ, data).getUniqueId());
        }

        for (int z = minZ; z <= maxZ; z++) {
            int y1 = getYForDisplay(world, minX, z);
            spawned.add(spawnDisplay(world, minX, y1, z, data).getUniqueId());
            int y2 = getYForDisplay(world, maxX, z);
            spawned.add(spawnDisplay(world, maxX, y2, z, data).getUniqueId());
        }

        displaysByOwner.put(owner.getUniqueId(), spawned);

        updateVisibilityForAllPlayers(owner);
    }

    public void clear(Player owner) {
        List<UUID> ids = displaysByOwner.remove(owner.getUniqueId());
        if (ids == null) return;

        for (UUID id : ids) {
            var e = Bukkit.getEntity(id);
            if (e != null) e.remove();
        }
        displaysByOwner.remove(owner.getUniqueId());
        PlayerInteractionListener.clearPosHashMaps(owner);
    }


    private void updateVisibilityForAllPlayers(Player owner) {
        UUID ownerId = owner.getUniqueId();
        List<UUID> ids = displaysByOwner.get(ownerId);
        if (ids == null) return;

        for (Player p : Bukkit.getOnlinePlayers()) {
            boolean isOwner = p.getUniqueId().equals(ownerId);

            for (UUID displayId : ids) {
                var e = Bukkit.getEntity(displayId);
                if (!(e instanceof BlockDisplay bd)) continue;

                if (isOwner) p.showEntity(plugin, bd);
                else p.hideEntity(plugin, bd);
            }
        }
    }

    private BlockDisplay spawnDisplay(World world, int bx, int by, int bz, BlockData data) {
        Location loc = new Location(world, bx + 0.5, by, bz + 0.5);

        BlockDisplay bd = world.spawn(loc, BlockDisplay.class, entity -> {
            entity.setBlock(data);

            entity.setTransformation(new Transformation(
                    new Vector3f(-0.1f, 0.25f, -0.1f), // translation
                    entity.getTransformation().getLeftRotation(),
                    new Vector3f(0.2f, 0.2f, 0.2f), // scale
                    entity.getTransformation().getRightRotation()
            ));

            entity.setBillboard(Display.Billboard.FIXED);
            entity.setPersistent(false);

            entity.setInterpolationDelay(0);
            entity.setInterpolationDuration(0);
        });

        return bd;
    }

    private void validateSameWorld(Location a, Location b) {
        if (a == null || b == null || a.getWorld() == null || b.getWorld() == null)
            throw new IllegalArgumentException("Locations/world cannot be null");
        if (!a.getWorld().equals(b.getWorld()))
            throw new IllegalArgumentException("Both locations must be in the same world.");
    }

    public void hideAllFrom(Player joiningPlayer) {
        for (Map.Entry<UUID, List<UUID>> entry : displaysByOwner.entrySet()) {
            UUID ownerId = entry.getKey();
            boolean isOwner = ownerId.equals(joiningPlayer.getUniqueId());

            for (UUID displayId : entry.getValue()) {
                var e = Bukkit.getEntity(displayId);
                if (!(e instanceof BlockDisplay bd)) continue;

                if (isOwner) {
                    joiningPlayer.showEntity(plugin, bd);
                } else {
                    joiningPlayer.hideEntity(plugin, bd);
                }
            }
        }
    }

}
