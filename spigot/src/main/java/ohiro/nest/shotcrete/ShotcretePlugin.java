package ohiro.nest.shotcrete;

import java.io.IOException;
import java.io.File;
import ohiro.nest.shotcrete.api.ShotcreteAPI;
import ohiro.nest.shotcrete.api.ShotcreteMode;
import ohiro.nest.shotcrete.command.ShotcreteCommandHandler;
import ohiro.nest.shotcrete.core.ActionRecorder;
import ohiro.nest.shotcrete.core.ModeManager;
import ohiro.nest.shotcrete.core.ProtectionService;
import ohiro.nest.shotcrete.lang.MessageManager;
import ohiro.nest.shotcrete.lang.PlayerLocaleManager;
import ohiro.nest.shotcrete.platform.BukkitActor;
import ohiro.nest.shotcrete.platform.BukkitPlatform;
import ohiro.nest.shotcrete.platform.BukkitProtectionWorld;
import ohiro.nest.shotcrete.platform.BukkitServerView;
import ohiro.nest.shotcrete.platform.Platform;
import ohiro.nest.shotcrete.scheduler.FoliaScheduler;
import ohiro.nest.shotcrete.scheduler.SpigotScheduler;
import ohiro.nest.shotcrete.scheduler.TaskScheduler;

import org.bstats.bukkit.Metrics;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.UUID;

public class ShotcretePlugin extends JavaPlugin implements ShotcreteAPI {

    /** bStats のプラグインID（0 の間は送信しない） */
    private static final int BSTATS_PLUGIN_ID = 36362;

    private final ModeManager modes = new ModeManager();

    private ProtectionService protection;
    private ShotcreteCommandHandler commands;
    private MessageManager messageManager;

    /** 環境に合わせたスケジューラ */
    private TaskScheduler taskScheduler;

    @Override
    public void onEnable() {
        // 旧名（shotcrete）からの移行。データフォルダに触れる処理より前に行う
        for (org.bukkit.plugin.Plugin other : getServer().getPluginManager().getPlugins()) {
            if (other != this && other.getName().equalsIgnoreCase(getName())) {
                getLogger().severe("旧版の " + other.getName() + " が読み込まれています。旧jarを削除して再起動してください。");
                getServer().getPluginManager().disablePlugin(this);
                return;
            }
        }
        if (!DataFolderMigrator.migrate(getDataFolder(), getLogger())) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            taskScheduler = new FoliaScheduler(this);
        } catch (ClassNotFoundException e) {
            taskScheduler = new SpigotScheduler(this);
        }

        saveDefaultConfig();

        Platform platform = new BukkitPlatform(this);

        messageManager = new MessageManager(platform);
        messageManager.loadServer(getConfig().getString("language", "auto"));
        PlayerLocaleManager localeManager = new PlayerLocaleManager(platform, messageManager,
                () -> getConfig().getString("language", "auto"));

        ActionRecorder actions = new ActionRecorder(modes);
        protection = new ProtectionService(
                new BukkitProtectionWorld(this, taskScheduler), modes, actions);
        commands = new ShotcreteCommandHandler(new BukkitServerView(getServer()), modes,
                this::setMode, messageManager, localeManager, () -> {
                    String failed = findUnreadable(platform);
                    if (failed != null) return failed;
                    saveDefaultConfig();
                    reloadConfig();
                    messageManager.reload(getConfig().getString("language", "auto"));
                    return null;
                });

        getServer().getPluginManager().registerEvents(new PlayerActionTracker(actions), this);
        getServer().getPluginManager().registerEvents(
                new ShotcreteListener(this, protection, modes), this);

        taskScheduler.runTaskTimer(() -> {
            protection.cleanupStale();
            actions.purge();
        }, 40L, 40L);

        getServer().getServicesManager().register(ShotcreteAPI.class, this, this, ServicePriority.Normal);

        getLogger().info(messageManager.get(messageManager.getServerLocale(), "plugin.enabled"));

        if (BSTATS_PLUGIN_ID > 0) {
            new Metrics(this, BSTATS_PLUGIN_ID);
        }
    }

    @Override
    public void onDisable() {
        modes.clear();
        if (protection != null) {
            protection.clear();
        }
        if (taskScheduler != null) {
            taskScheduler.cancelAll();
        }
        if (messageManager != null) {
            getLogger().info(messageManager.get(messageManager.getServerLocale(), "plugin.disabled"));
        }
    }

    private static String findUnreadable(Platform platform) {
        File[] files = platform.dataFolder().listFiles((dir, name) -> name.equals("config.yml")
                || name.startsWith("messages_") && name.endsWith(".yml"));
        if (files == null) return null;
        for (File file : files) {
            try {
                platform.loadYamlStrict(file);
            } catch (IOException e) {
                platform.logger().warning(file.getName() + ": " + e.getMessage());
                return file.getName();
            }
        }
        return null;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        commands.execute(BukkitActor.of(sender), args);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command,
                                      String alias, String[] args) {
        return commands.complete(BukkitActor.of(sender), args);
    }

    @Override
    public ShotcreteMode getMode(Player player) {
        return modes.get(player.getUniqueId());
    }

    @Override
    public void setMode(Player player, ShotcreteMode mode) {
        setMode(player.getUniqueId(), mode);
    }

    private void setMode(UUID uuid, ShotcreteMode mode) {
        modes.set(uuid, mode);
        if (mode == ShotcreteMode.OFF) {
            protection.unprotectByPlayer(uuid);
        }
    }

    @Override
    public boolean protect(Plugin owner, Block block) {
        return protection.protectForPlugin(BukkitProtectionWorld.key(block), owner.getName(), owner);
    }

    @Override
    public boolean unprotect(Plugin owner, Block block) {
        return protection.unprotectForPlugin(BukkitProtectionWorld.key(block), owner.getName());
    }

    @Override
    public void unprotectAll(Plugin owner) {
        protection.unprotectAllForPlugin(owner.getName());
    }

    @Override
    public boolean isProtected(Block block) {
        return protection.isProtected(BukkitProtectionWorld.key(block));
    }
}
