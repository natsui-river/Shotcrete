package ohiro.nest.shotcrete.core;

import java.util.List;
import java.util.UUID;

/**
 * 有効なプレイヤーの操作を ActionCauses に記録する。
 * その近くで落下が始まったら、ProtectionService がそのプレイヤーの保護にする。
 */
public class ActionRecorder {

    private final ActionCauses causes = new ActionCauses();
    private final ModeManager modes;

    public ActionRecorder(ModeManager modes) {
        this.modes = modes;
    }

    public void record(UUID player, BlockKey pos) {
        if (!modes.isEnabled(player)) return;
        causes.record(pos.world, pos.x, pos.y, pos.z, player);
    }

    public void flow(BlockKey from, BlockKey to, boolean dragonEgg) {
        ActionCauses.Cause cause = find(from);
        if (cause == null) return;
        // 卵は移動先が遠いので、元の位置の原因をそのまま引き継ぐ
        if (dragonEgg) {
            causes.record(to.world, to.x, to.y, to.z, cause.player);
        } else {
            causes.flow(to.world, to.x, to.y, to.z, cause);
        }
    }

    public void redstone(BlockKey pos) {
        ActionCauses.Cause cause = find(pos);
        // 期限は延ばさない（クロック回路で残り続けないようにする）
        if (cause != null) inherit(pos, cause);
    }

    public void piston(BlockKey piston, List<BlockKey> moved, int dx, int dy, int dz) {
        ActionCauses.Cause cause = find(piston);
        if (cause == null) return;
        for (BlockKey pos : moved) {
            inherit(pos, cause);
            inherit(pos.offset(dx, dy, dz), cause);
        }
    }

    public UUID findPlayer(BlockKey pos) {
        ActionCauses.Cause cause = find(pos);
        return cause == null ? null : cause.player;
    }

    public void purge() {
        causes.purge();
    }

    private ActionCauses.Cause find(BlockKey pos) {
        return causes.find(pos.world, pos.x, pos.y, pos.z);
    }

    private void inherit(BlockKey pos, ActionCauses.Cause cause) {
        causes.inherit(pos.world, pos.x, pos.y, pos.z, cause);
    }
}
