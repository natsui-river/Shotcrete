package ohiro.nest.shotcrete.scheduler;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.function.Consumer;

public class FoliaScheduler implements TaskScheduler {

    private final Plugin plugin;

    private Method getGlobalRegionSchedulerMethod;
    private Method globalExecuteMethod;
    private Method globalRunAtFixedRateMethod;
    private Method globalCancelTasksMethod;

    private Method getRegionSchedulerMethod;
    private Method regionExecuteMethod;

    private Method getAsyncSchedulerMethod;
    private Method asyncCancelTasksMethod;

    public FoliaScheduler(Plugin plugin) {
        this.plugin = plugin;

        try {
            getGlobalRegionSchedulerMethod = Bukkit.class.getMethod("getGlobalRegionScheduler");
            Object globalScheduler = getGlobalRegionSchedulerMethod.invoke(null);
            globalExecuteMethod = globalScheduler.getClass().getMethod("execute", Plugin.class, Runnable.class);
            globalRunAtFixedRateMethod = globalScheduler.getClass().getMethod("runAtFixedRate", Plugin.class, Consumer.class, long.class, long.class);
            globalCancelTasksMethod = globalScheduler.getClass().getMethod("cancelTasks", Plugin.class);

            getRegionSchedulerMethod = Bukkit.class.getMethod("getRegionScheduler");
            Object regionScheduler = getRegionSchedulerMethod.invoke(null);
            regionExecuteMethod = regionScheduler.getClass().getMethod("execute", Plugin.class, Location.class, Runnable.class);

            getAsyncSchedulerMethod = Bukkit.class.getMethod("getAsyncScheduler");
            Object asyncScheduler = getAsyncSchedulerMethod.invoke(null);
            asyncCancelTasksMethod = asyncScheduler.getClass().getMethod("cancelTasks", Plugin.class);
        } catch (Exception e) {
            // Foliaではない、またはバージョン違いの場合は無視され、フォールバックが使用される
        }
    }

    @Override
    public void runTask(Runnable runnable) {
        if (globalExecuteMethod != null && getGlobalRegionSchedulerMethod != null) {
            try {
                Object scheduler = getGlobalRegionSchedulerMethod.invoke(null);
                globalExecuteMethod.invoke(scheduler, plugin, runnable);
                return;
            } catch (Exception ignored) {}
        }
        plugin.getServer().getScheduler().runTask(plugin, runnable);
    }

    @Override
    public void runTaskAt(Location location, Runnable runnable) {
        if (regionExecuteMethod != null && getRegionSchedulerMethod != null) {
            try {
                Object scheduler = getRegionSchedulerMethod.invoke(null);
                regionExecuteMethod.invoke(scheduler, plugin, location, runnable);
                return;
            } catch (Exception ignored) {}
        }
        plugin.getServer().getScheduler().runTask(plugin, runnable);
    }

    @Override
    public void runTaskTimer(Runnable runnable, long delayTicks, long periodTicks) {
        if (globalRunAtFixedRateMethod != null && getGlobalRegionSchedulerMethod != null) {
            try {
                long delay = Math.max(1, delayTicks);
                long period = Math.max(1, periodTicks);
                Object scheduler = getGlobalRegionSchedulerMethod.invoke(null);

                Consumer<Object> taskConsumer = scheduledTask -> runnable.run();
                globalRunAtFixedRateMethod.invoke(scheduler, plugin, taskConsumer, delay, period);
                return;
            } catch (Exception ignored) {}
        }
        plugin.getServer().getScheduler().runTaskTimer(plugin, runnable, delayTicks, periodTicks);
    }

    @Override
    public void cancelAll() {
        try {
            if (globalCancelTasksMethod != null && getGlobalRegionSchedulerMethod != null) {
                Object global = getGlobalRegionSchedulerMethod.invoke(null);
                globalCancelTasksMethod.invoke(global, plugin);
            }
            if (asyncCancelTasksMethod != null && getAsyncSchedulerMethod != null) {
                Object async = getAsyncSchedulerMethod.invoke(null);
                asyncCancelTasksMethod.invoke(async, plugin);
            }
        } catch (Exception ignored) {}

        // フォールバックとして通常のSpigotタスクもキャンセル
        try {
            plugin.getServer().getScheduler().cancelTasks(plugin);
        } catch (Exception ignored) {}
    }
}