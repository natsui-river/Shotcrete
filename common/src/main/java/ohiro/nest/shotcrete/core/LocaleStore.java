package ohiro.nest.shotcrete.core;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** プレイヤーが手動設定した言語。ファイルの読み書きはローダー側で行う。 */
public class LocaleStore {

    private final Map<UUID, String> locales = new ConcurrentHashMap<>();

    public void load(ConfigNode config) {
        locales.clear();
        for (String uuid : config.childKeys("players")) {
            String locale = config.getString("players." + uuid + ".locale");
            if (locale == null) continue;
            try {
                locales.put(UUID.fromString(uuid), locale);
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    /** locale が null なら手動設定を解除する */
    public void set(ConfigNode config, UUID uuid, String locale) {
        if (locale == null) {
            locales.remove(uuid);
        } else {
            locales.put(uuid, locale);
        }
        config.set("players." + uuid + ".locale", locale);
    }

    public String get(UUID uuid) {
        return locales.get(uuid);
    }
}
