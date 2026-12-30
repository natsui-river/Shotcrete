package ohiro.nest.shotcrete.core;

import ohiro.nest.shotcrete.api.ShotcreteMode;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ModeManager {

    /** OFF のプレイヤーは登録しない。Folia では複数スレッドから参照される */
    private final Map<UUID, ShotcreteMode> modes = new ConcurrentHashMap<>();

    public ShotcreteMode get(UUID uuid) {
        return modes.getOrDefault(uuid, ShotcreteMode.OFF);
    }

    public void set(UUID uuid, ShotcreteMode mode) {
        if (mode == ShotcreteMode.OFF) {
            modes.remove(uuid);
        } else {
            modes.put(uuid, mode);
        }
    }

    public boolean isEnabled(UUID uuid) { return get(uuid) != ShotcreteMode.OFF; }
    public boolean isAdvanced(UUID uuid) { return get(uuid) == ShotcreteMode.ADVANCED; }
    public void clear() { modes.clear(); }
}
