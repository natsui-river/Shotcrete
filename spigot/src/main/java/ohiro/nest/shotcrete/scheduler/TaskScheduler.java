package ohiro.nest.shotcrete.scheduler;

import org.bukkit.Location;

public interface TaskScheduler {

    void runTask(Runnable runnable);

    /**
     * 指定したLocationを含むリージョン（チャンク）で同期タスクを実行します。
     * Folia環境でブロックやエンティティを操作する際は、必ずこれを使用してください。
     * @param location 対象のLocation
     * @param runnable 実行するタスク
     */
    void runTaskAt(Location location, Runnable runnable);

    void runTaskTimer(Runnable runnable, long delayTicks, long periodTicks);

    void cancelAll();
}