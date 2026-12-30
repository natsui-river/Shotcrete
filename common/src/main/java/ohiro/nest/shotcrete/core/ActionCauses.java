package ohiro.nest.shotcrete.core;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** プレイヤーの操作が影響した位置を短時間だけ覚える。 */
public class ActionCauses {

    /** 覚えておく時間。溶岩の流れ（約1.5秒間隔）より長くする */
    private static final long LIFETIME_MS = 2000L;
    /** 流れた先に延ばす時間 */
    private static final long FLOW_EXTENSION_MS = 250L;
    /** 操作位置からの距離（3軸の差の合計）。松明やドアの上下を挟んで届く範囲 */
    private static final int RANGE = 2;

    public static final class Cause {
        public final UUID player;
        private final long expires;

        private Cause(UUID player, long expires) {
            this.player = player;
            this.expires = expires;
        }
    }

    private final Map<String, Cause> causes = new ConcurrentHashMap<>();

    /** プレイヤーの操作を記録する */
    public void record(UUID world, int x, int y, int z, UUID player) {
        put(world, x, y, z, new Cause(player, System.currentTimeMillis() + LIFETIME_MS));
    }

    /** 期限を変えずに別の位置へ引き継ぐ */
    public void inherit(UUID world, int x, int y, int z, Cause cause) {
        put(world, x, y, z, cause);
    }

    /** 液体の流れ。期限を少し延ばして引き継ぐ */
    public void flow(UUID world, int x, int y, int z, Cause cause) {
        put(world, x, y, z, new Cause(cause.player, cause.expires + FLOW_EXTENSION_MS));
    }

    /** @return 近くの有効な原因。なければ null */
    public Cause find(UUID world, int x, int y, int z) {
        if (causes.isEmpty()) return null;
        long now = System.currentTimeMillis();
        for (int dx = -RANGE; dx <= RANGE; dx++) {
            int ry = RANGE - Math.abs(dx);
            for (int dy = -ry; dy <= ry; dy++) {
                int rz = ry - Math.abs(dy);
                for (int dz = -rz; dz <= rz; dz++) {
                    Cause c = causes.get(BlockKey.of(world, x + dx, y + dy, z + dz));
                    if (c != null && c.expires >= now) return c;
                }
            }
        }
        return null;
    }

    public void purge() {
        long now = System.currentTimeMillis();
        for (Iterator<Cause> it = causes.values().iterator(); it.hasNext(); ) {
            if (it.next().expires < now) it.remove();
        }
    }

    private void put(UUID world, int x, int y, int z, Cause cause) {
        causes.put(BlockKey.of(world, x, y, z), cause);
    }
}
