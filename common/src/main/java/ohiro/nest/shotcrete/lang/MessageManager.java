package ohiro.nest.shotcrete.lang;

import ohiro.nest.shotcrete.core.LocaleCodes;
import ohiro.nest.shotcrete.platform.ConfigFile;
import ohiro.nest.shotcrete.platform.Platform;

import java.io.File;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 多言語メッセージを管理するクラス。
 *
 * 言語ファイルは、その言語が最初に必要になったときにだけデータフォルダへ展開する。
 * キーがない場合は JAR 内の同じ言語、次に JAR 内の en で補う。
 */
public class MessageManager {

    private static final String FALLBACK_LOCALE = LocaleCodes.FALLBACK;

    private static final class Messages {
        private final ConfigFile file;
        private final ConfigFile bundled;

        private Messages(ConfigFile file, ConfigFile bundled) {
            this.file = file;
            this.bundled = bundled;
        }

        private String get(String key) {
            String value = file.getString(key);
            return value == null && bundled != null ? bundled.getString(key) : value;
        }
    }

    private final Platform platform;
    private final Map<String, Messages> cache = new ConcurrentHashMap<>();
    private volatile String serverLocale = FALLBACK_LOCALE;
    private volatile ConfigFile fallback;

    public MessageManager(Platform platform) {
        this.platform = platform;
    }

    /** 指定言語を読み込む。対応していない言語なら false */
    public boolean load(String locale) {
        if (locale == null) return false;
        if (cache.containsKey(locale)) return true;
        if (!isSupported(locale)) return false;
        synchronized (this) {
            if (!cache.containsKey(locale)) {
                cache.put(locale, loadMessages(locale));
            }
        }
        return true;
    }

    /** サーバーの言語を設定する。"auto" は JVM のロケールを使う */
    public void loadServer(String configured) {
        boolean auto = configured == null || "auto".equalsIgnoreCase(configured);
        String locale = auto ? LocaleCodes.normalize(java.util.Locale.getDefault().toString())
                : configured.toLowerCase(java.util.Locale.ROOT);
        if (!isSupported(locale)) locale = LocaleCodes.normalize(locale);
        if (!load(locale)) {
            if (!auto) {
                platform.logger().warning("Unsupported language '" + configured
                        + "'. Falling back to '" + FALLBACK_LOCALE + "'.");
            }
            locale = FALLBACK_LOCALE;
            load(locale);
        }
        serverLocale = locale;
    }

    public synchronized void reload(String configured) {
        cache.clear();
        fallback = null;
        loadServer(configured);
    }

    public String get(String locale, String key) {
        if (!load(locale)) locale = serverLocale;
        Messages messages = cache.get(locale);
        String raw = messages == null ? null : messages.get(key);
        if (raw == null) raw = fallback().getString(key);
        if (raw == null) raw = key;
        return platform.colorize(raw);
    }

    /** replacements は "placeholder", "value" の繰り返し */
    public String get(String locale, String key, String... replacements) {
        return LocaleCodes.replace(get(locale, key), replacements);
    }

    public boolean isSupported(String locale) {
        if (!LocaleCodes.isValid(locale)) return false;
        return LocaleCodes.BUNDLED.contains(locale) || dataFile(locale).exists();
    }

    public Set<String> getAvailableLocales() {
        Set<String> result = new TreeSet<>(LocaleCodes.BUNDLED);
        String[] names = platform.dataFolder().list();
        if (names != null) {
            for (String name : names) {
                if (name.startsWith("messages_") && name.endsWith(".yml")) {
                    String code = name.substring("messages_".length(), name.length() - ".yml".length());
                    if (LocaleCodes.isValid(code)) result.add(code);
                }
            }
        }
        return result;
    }

    public String getServerLocale() {
        return serverLocale;
    }

    private File dataFile(String locale) {
        return new File(platform.dataFolder(), "messages_" + locale + ".yml");
    }

    private Messages loadMessages(String locale) {
        String fileName = "messages_" + locale + ".yml";
        File file = dataFile(locale);
        if (!file.exists() && platform.hasResource(fileName)) {
            platform.saveResource(fileName);
        }
        new LangMigrator(platform).migrateIfNeeded(locale);
        return new Messages(platform.loadYaml(file), platform.readResource(fileName));
    }

    private ConfigFile fallback() {
        ConfigFile result = fallback;
        if (result == null) {
            result = platform.readResource("messages_" + FALLBACK_LOCALE + ".yml");
            if (result == null) result = platform.newYaml();
            fallback = result;
        }
        return result;
    }
}
