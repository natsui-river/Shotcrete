package ohiro.nest.shotcrete.platform;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

public class BukkitActor implements CommandActor {

    private final CommandSender sender;

    private BukkitActor(CommandSender sender) {
        this.sender = sender;
    }

    public static CommandActor of(CommandSender sender) {
        return sender instanceof Player ? of((Player) sender) : new BukkitActor(sender);
    }

    public static BukkitPlayer of(Player player) {
        return new BukkitPlayer(player);
    }

    public CommandSender sender() { return sender; }

    @Override public void sendMessage(String message) { sender.sendMessage(message); }
    @Override public boolean hasPermission(String permission) { return sender.hasPermission(permission); }

    public static final class BukkitPlayer extends BukkitActor implements PlayerActor {

        private final Player player;

        private BukkitPlayer(Player player) {
            super(player);
            this.player = player;
        }

        public Player handle() { return player; }

        @Override public UUID uuid() { return player.getUniqueId(); }
        @Override public String name() { return player.getName(); }
        @Override public boolean isOnline() { return player.isOnline(); }

        /**
         * プレイヤーのロケール文字列を取得する。
         * getLocale() は 1.12+ で利用可能。それ以前は空文字を返す。
         */
        @Override
        public String locale() {
            try {
                return player.getLocale();
            } catch (NoSuchMethodError e) {
                return "";
            }
        }
    }
}
