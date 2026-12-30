package ohiro.nest.shotcrete.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** どのブロックを誰が保護しているか。持ち主は、プレイヤーなら UUID、プラグインなら名前（String）。 */
public class ProtectionRegistry {

    private final Map<String, Set<Object>> owners = new ConcurrentHashMap<>();

    public boolean isEmpty() { return owners.isEmpty(); }
    public int size() { return owners.size(); }
    public boolean isProtected(String key) { return owners.containsKey(key); }
    /** 保護されているキーの写し */
    public List<String> keys() { return new ArrayList<>(owners.keySet()); }

    /** @return 持ち主。いなければ null */
    public Set<Object> owners(String key) { return owners.get(key); }

    public boolean hasOwner(String key, Object owner) {
        Set<Object> set = owners.get(key);
        return set != null && set.contains(owner);
    }

    public void add(String key, Object owner) {
        owners.computeIfAbsent(key, k -> ConcurrentHashMap.newKeySet()).add(owner);
    }

    /** @return その持ち主がいて外せたら true。持ち主がいなくなれば保護も消える */
    public boolean removeOwner(String key, Object owner) {
        Set<Object> set = owners.get(key);
        if (set == null || !set.remove(owner)) return false;
        if (set.isEmpty()) owners.remove(key);
        return true;
    }

    public void remove(String key) { owners.remove(key); }
    public void clear() { owners.clear(); }

    /**
     * 保護を移動先へ移す。連なったブロックが同時に動くので、すべて外してから付ける。
     *
     * @param moves 移動前のキー → 移動後のキー。保護されていないものは無視する
     * @return 実際に移したもの
     */
    public Map<String, String> move(Map<String, String> moves) {
        Map<String, String> moved = new HashMap<>();
        Map<String, Set<Object>> toAdd = new HashMap<>();
        for (Map.Entry<String, String> move : moves.entrySet()) {
            Set<Object> set = owners.get(move.getKey());
            if (set == null) continue;
            Set<Object> copy = ConcurrentHashMap.newKeySet();
            copy.addAll(set);
            toAdd.put(move.getValue(), copy);
            moved.put(move.getKey(), move.getValue());
        }
        for (String key : moved.keySet()) owners.remove(key);
        owners.putAll(toAdd);
        return moved;
    }
}
