package ohiro.nest.shotcrete.platform;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/** Bukkit の設定を common から扱うためのアダプター */
public final class BukkitConfig implements ConfigFile {

    private final FileConfiguration config;

    public BukkitConfig(FileConfiguration config) {
        this.config = config;
    }

    @Override public Set<String> keys() { return config.getKeys(true); }

    @Override
    public Set<String> childKeys(String path) {
        ConfigurationSection section = config.getConfigurationSection(path);
        return section == null ? Collections.<String>emptySet() : section.getKeys(false);
    }

    @Override public boolean isSection(String key) { return config.isConfigurationSection(key); }
    @Override public boolean isSet(String key) { return config.isSet(key); }
    @Override public Object get(String key) { return config.get(key); }
    @Override public void set(String key, Object value) { config.set(key, value); }
    @Override public int getInt(String key, int def) { return config.getInt(key, def); }
    @Override public double getDouble(String key) { return config.getDouble(key); }
    @Override public boolean getBoolean(String key, boolean def) { return config.getBoolean(key, def); }
    @Override public String getString(String key) { return config.getString(key); }
    @Override public List<String> getStringList(String key) { return config.getStringList(key); }
    @Override public void save(File file) throws IOException { config.save(file); }
}
