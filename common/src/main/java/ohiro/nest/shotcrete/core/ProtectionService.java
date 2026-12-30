package ohiro.nest.shotcrete.core;

import ohiro.nest.shotcrete.api.ShotcreteMode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class ProtectionService {

    private static final int[][] ADJACENT = {
            {0, 1, 0}, {0, -1, 0}, {0, 0, -1}, {0, 0, 1}, {1, 0, 0}, {-1, 0, 0}
    };

    private final ProtectionRegistry registry = new ProtectionRegistry();
    private final ProtectionWorld world;
    private final ModeManager modes;
    private final ActionRecorder actions;

    public ProtectionService(ProtectionWorld world, ModeManager modes, ActionRecorder actions) {
        this.world = world;
        this.modes = modes;
        this.actions = actions;
    }

    public boolean isEmpty() { return registry.isEmpty(); }

    public boolean isProtected(BlockKey pos) {
        return registry.isProtected(pos.toString());
    }

    public void onPlace(UUID player, BlockKey pos) {
        if (!modes.isEnabled(player)) return;
        if (isProtectable(pos, modes.isAdvanced(player))) {
            protect(pos, player, null);
        }
    }

    public void onBreak(UUID player, BlockKey broken) {
        if (!modes.isEnabled(player)) return;

        boolean advanced = modes.isAdvanced(player);
        for (int[] d : ADJACENT) {
            BlockKey adjacent = broken.offset(d[0], d[1], d[2]);
            if (isProtectable(adjacent, advanced)) {
                protect(adjacent, player, null);
                propagateUpward(adjacent, player, advanced);
            }
        }
    }

    public void unprotectByPlayer(UUID player) {
        removeOwnerEverywhere(player);
    }

    public boolean protectForPlugin(BlockKey pos, String pluginName, Object plugin) {
        return isProtectable(pos, true) && protect(pos, pluginName, plugin);
    }

    public boolean unprotectForPlugin(BlockKey pos, String pluginName) {
        return removeOwner(pos.toString(), pluginName);
    }

    public void unprotectAllForPlugin(String pluginName) {
        removeOwnerEverywhere(pluginName);
    }

    public boolean onPhysics(BlockKey pos, String typeName) {
        if (registry.isEmpty() || !ProtectableBlocks.isProtectable(typeName, true)) return false;

        String key = pos.toString();
        if (!registry.isProtected(key)) return false;

        Set<Object> owners = registry.owners(key);
        if (owners != null) {
            for (Object owner : owners) {
                // プラグインの保護は指定されたブロックだけ。上には広げない
                if (owner instanceof UUID) {
                    UUID uuid = (UUID) owner;
                    propagateUpward(pos, uuid, modes.isAdvanced(uuid));
                }
            }
        }
        return true;
    }

    public boolean onFallingSpawn(BlockKey pos) {
        return isProtected(pos);
    }

    // 未保護でも、プレイヤーの操作が原因の落下ならここで保護する
    public boolean onFallingChange(BlockKey pos) {
        return isProtected(pos) || protectIfCausedByPlayer(pos);
    }

    public void restoreLater(BlockKey pos, String typeName) {
        world.runAt(pos, () -> {
            if (world.typeName(pos).equals("AIR")) {
                world.placeBlock(pos, typeName);
                // 持ち主は registry に残っているので、目印だけ付け直す
                if (isProtected(pos)) {
                    world.mark(pos);
                }
            }
        });
    }

    public void onPistonMove(List<BlockKey> blocks, int dx, int dy, int dz) {
        if (registry.isEmpty() || blocks.isEmpty()) return;

        Map<String, String> moves = new HashMap<>();
        for (BlockKey pos : blocks) {
            moves.put(pos.toString(), pos.offset(dx, dy, dz).toString());
        }

        Map<String, String> moved = registry.move(moves);
        for (String oldKey : moved.keySet()) {
            later(oldKey, world::unmark);
        }
        for (String newKey : moved.values()) {
            later(newKey, world::mark);
        }
    }

    public void cleanupStale() {
        if (registry.isEmpty()) return;

        for (String key : registry.keys()) {
            BlockKey pos = BlockKey.parse(key);
            if (pos == null) {
                registry.remove(key);
                continue;
            }
            try {
                if (!world.isLoaded(pos)) continue;

                world.runAt(pos, () -> {
                    String type = world.typeName(pos);
                    // ピストンによる移動中（MOVING_PISTON）は判定をスキップする
                    if (type.equals("MOVING_PISTON")) return;
                    if (!ProtectableBlocks.isProtectable(type, true)) {
                        registry.remove(key);
                        try { world.unmark(pos); } catch (Exception ignored) {}
                    }
                });
            } catch (Exception e) {
                registry.remove(key);
            }
        }
    }

    public void clear() {
        registry.clear();
    }

    private boolean isProtectable(BlockKey pos, boolean advanced) {
        return ProtectableBlocks.isProtectable(world.typeName(pos), advanced);
    }

    private boolean protectIfCausedByPlayer(BlockKey pos) {
        UUID uuid = actions.findPlayer(pos);
        if (uuid == null) return false;
        ShotcreteMode mode = modes.get(uuid);
        if (mode == ShotcreteMode.OFF) return false;
        boolean advanced = mode == ShotcreteMode.ADVANCED;
        // 着地時は block が空気などなので、ここで除外される
        if (!isProtectable(pos, advanced) || !protect(pos, uuid, null)) return false;
        propagateUpward(pos, uuid, advanced);
        return true;
    }

    private boolean protect(BlockKey pos, Object owner, Object pluginOwner) {
        String key = pos.toString();
        if (!registry.hasOwner(key, owner)) {
            UUID playerId = owner instanceof UUID ? (UUID) owner : null;
            if (!world.allowProtect(pos, playerId, pluginOwner)) return false;
            registry.add(key, owner);
        }
        world.mark(pos);
        return true;
    }

    private void propagateUpward(BlockKey base, UUID owner, boolean advanced) {
        BlockKey above = base.offset(0, 1, 0);
        int limit = 320;
        while (limit-- > 0 && isProtectable(above, advanced)) {
            if (registry.hasOwner(above.toString(), owner)) break;
            if (!protect(above, owner, null)) break;
            above = above.offset(0, 1, 0);
        }
    }

    private void removeOwnerEverywhere(Object owner) {
        for (String key : new ArrayList<>(registry.keys())) {
            removeOwner(key, owner);
        }
    }

    private boolean removeOwner(String key, Object owner) {
        if (!registry.removeOwner(key, owner)) return false;
        if (!registry.isProtected(key)) {
            later(key, world::unmark);
        }
        return true;
    }

    private interface BlockAction {
        void accept(BlockKey pos);
    }

    /** キーの位置を担当するスレッドで処理する */
    private void later(String key, BlockAction action) {
        BlockKey pos = BlockKey.parse(key);
        if (pos == null) return;
        try {
            world.runAt(pos, () -> action.accept(pos));
        } catch (Exception ignored) {}
    }
}
