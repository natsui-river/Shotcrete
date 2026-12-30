package ohiro.nest.shotcrete.platform;

import org.bukkit.ChatColor;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;

public class BukkitPlatform implements Platform {

    private final Plugin plugin;

    public BukkitPlatform(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override public Logger logger() { return plugin.getLogger(); }
    @Override public File dataFolder() { return plugin.getDataFolder(); }
    @Override public boolean hasResource(String path) { return plugin.getResource(path) != null; }

    @Override
    public ConfigFile readResource(String path) {
        InputStream stream = plugin.getResource(path);
        if (stream == null) return null;
        try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return new BukkitConfig(YamlConfiguration.loadConfiguration(reader));
        } catch (IOException e) {
            return null;
        }
    }

    @Override public void saveResource(String path) { plugin.saveResource(path, false); }

    @Override
    public ConfigFile loadYaml(File file) {
        return new BukkitConfig(YamlConfiguration.loadConfiguration(file));
    }

    @Override
    public ConfigFile loadYamlStrict(File file) throws IOException {
        YamlConfiguration config = new YamlConfiguration();
        try {
            config.load(file);
        } catch (InvalidConfigurationException e) {
            throw new IOException(e.getMessage(), e);
        }
        return new BukkitConfig(config);
    }

    @Override public ConfigFile newYaml() { return new BukkitConfig(new YamlConfiguration()); }

    @Override
    public String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
