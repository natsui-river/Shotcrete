package ohiro.nest.shotcrete.api;

import org.bukkit.block.Block;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.Plugin;

import java.util.UUID;

/**
 * ブロックに新しい持ち主の保護が付く直前に呼ばれる。キャンセルすると保護しない。
 * ピストンで保護が移動するときは呼ばれない。
 */
public class ShotcreteProtectEvent extends Event implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Block block;
    private final UUID playerId;
    private final Plugin ownerPlugin;
    private boolean cancelled;

    public ShotcreteProtectEvent(Block block, UUID playerId, Plugin ownerPlugin) {
        this.block = block;
        this.playerId = playerId;
        this.ownerPlugin = ownerPlugin;
    }

    public Block getBlock() {
        return block;
    }

    /** 持ち主がプレイヤーならその UUID、そうでなければ null */
    public UUID getPlayerId() {
        return playerId;
    }

    /** 持ち主がプラグインならそのプラグイン、そうでなければ null */
    public Plugin getOwnerPlugin() {
        return ownerPlugin;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        cancelled = cancel;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
