package ohiro.nest.shotcrete.platform;

import ohiro.nest.shotcrete.api.ShotcreteProtectEvent;
import ohiro.nest.shotcrete.core.BlockKey;
import ohiro.nest.shotcrete.core.ProtectionWorld;
import ohiro.nest.shotcrete.scheduler.TaskScheduler;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;

import java.util.UUID;

public class BukkitProtectionWorld implements ProtectionWorld {

    private static final String META_KEY = "shotcrete_protected";

    private final Plugin plugin;
    private final TaskScheduler scheduler;

    public BukkitProtectionWorld(Plugin plugin, TaskScheduler scheduler) {
        this.plugin = plugin;
        this.scheduler = scheduler;
    }

    public static BlockKey key(Block block) {
        return BlockKey.at(block.getWorld().getUID(), block.getX(), block.getY(), block.getZ());
    }

    private World world(BlockKey pos) {
        return plugin.getServer().getWorld(pos.world);
    }

    private Block block(BlockKey pos) {
        return world(pos).getBlockAt(pos.x, pos.y, pos.z);
    }

    @Override
    public String typeName(BlockKey pos) {
        return block(pos).getType().name();
    }

    @Override
    public void placeBlock(BlockKey pos, String typeName) {
        block(pos).setType(Material.valueOf(typeName));
    }

    @Override
    public void mark(BlockKey pos) {
        try {
            block(pos).setMetadata(META_KEY, new FixedMetadataValue(plugin, true));
        } catch (Exception ignored) {}
    }

    @Override
    public void unmark(BlockKey pos) {
        block(pos).removeMetadata(META_KEY, plugin);
    }

    @Override
    public void runAt(BlockKey pos, Runnable task) {
        World world = world(pos);
        if (world == null) return;
        scheduler.runTaskAt(new Location(world, pos.x, pos.y, pos.z), task);
    }

    @Override
    public boolean isLoaded(BlockKey pos) {
        World world = world(pos);
        return world != null && world.isChunkLoaded(pos.x >> 4, pos.z >> 4);
    }

    @Override
    public boolean allowProtect(BlockKey pos, UUID playerId, Object pluginOwner) {
        ShotcreteProtectEvent event = new ShotcreteProtectEvent(
                block(pos), playerId, (Plugin) pluginOwner);
        plugin.getServer().getPluginManager().callEvent(event);
        return !event.isCancelled();
    }
}
