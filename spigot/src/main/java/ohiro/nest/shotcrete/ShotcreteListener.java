package ohiro.nest.shotcrete;

import ohiro.nest.shotcrete.api.ShotcreteMode;
import ohiro.nest.shotcrete.core.BlockKey;
import ohiro.nest.shotcrete.core.ModeManager;
import ohiro.nest.shotcrete.core.ProtectionService;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.FallingBlock;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static ohiro.nest.shotcrete.platform.BukkitProtectionWorld.key;

public class ShotcreteListener implements Listener {

    private final Plugin plugin;
    private final ProtectionService protection;
    private final ModeManager modes;

    public ShotcreteListener(Plugin plugin, ProtectionService protection, ModeManager modes) {
        this.plugin = plugin;
        this.protection = protection;
        this.modes = modes;
    }

    @EventHandler
    public void onPluginDisable(PluginDisableEvent event) {
        if (event.getPlugin() != plugin) {
            protection.unprotectAllForPlugin(event.getPlugin().getName());
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        modes.set(uuid, ShotcreteMode.OFF);
        protection.unprotectByPlayer(uuid);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        protection.onPlace(event.getPlayer().getUniqueId(), key(event.getBlockPlaced()));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        protection.onBreak(event.getPlayer().getUniqueId(), key(event.getBlock()));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPhysics(BlockPhysicsEvent event) {
        if (protection.isEmpty()) return;
        Block block = event.getBlock();
        if (protection.onPhysics(key(block), block.getType().name())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        handlePiston(event.getBlocks(), event.getDirection());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPistonRetract(BlockPistonRetractEvent event) {
        // getBlocks()は移動前のブロック位置を返す。
        // 引き戻し後の移動先はピストン側（getDirection()方向）になる。
        handlePiston(event.getBlocks(), event.getDirection());
    }

    private void handlePiston(List<Block> blocks, BlockFace direction) {
        if (protection.isEmpty()) return;
        List<BlockKey> keys = new ArrayList<>();
        for (Block block : blocks) {
            keys.add(key(block));
        }
        protection.onPistonMove(keys, direction.getModX(), direction.getModY(), direction.getModZ());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntitySpawn(EntitySpawnEvent event) {
        if (protection.isEmpty() || !(event.getEntity() instanceof FallingBlock)) return;

        BlockKey pos = key(event.getLocation().getBlock());
        if (!protection.onFallingSpawn(pos)) return;

        event.setCancelled(true);
        protection.restoreLater(pos, material((FallingBlock) event.getEntity()).name());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityChangeBlock(EntityChangeBlockEvent event) {
        if (!(event.getEntity() instanceof FallingBlock)) return;

        BlockKey pos = key(event.getBlock());
        if (!protection.onFallingChange(pos)) return;

        event.setCancelled(true);
        FallingBlock falling = (FallingBlock) event.getEntity();
        Material material = material(falling);
        falling.remove();
        protection.restoreLater(pos, material.name());
    }

    @SuppressWarnings("deprecation")
    private static Material material(FallingBlock fallingBlock) {
        try {
            return fallingBlock.getBlockData().getMaterial();
        } catch (NoSuchMethodError | Exception e) {
            try {
                return fallingBlock.getMaterial();
            } catch (NoSuchMethodError | Exception e2) {
                return Material.SAND;
            }
        }
    }
}
