package ohiro.nest.shotcrete.platform;

import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class BukkitServerView implements ServerView {

    private final Server server;

    public BukkitServerView(Server server) {
        this.server = server;
    }

    @Override
    public List<PlayerActor> onlinePlayers() {
        List<PlayerActor> result = new ArrayList<>();
        for (Player player : server.getOnlinePlayers()) {
            result.add(BukkitActor.of(player));
        }
        return result;
    }

    @Override
    public List<PlayerActor> findPlayers(CommandActor sender, String input) {
        List<PlayerActor> result = new ArrayList<>();
        if (input.startsWith("@")) {
            CommandSender handle = ((BukkitActor) sender).sender();
            try {
                for (Entity entity : server.selectEntities(handle, input)) {
                    if (entity instanceof Player) result.add(BukkitActor.of((Player) entity));
                }
            } catch (IllegalArgumentException | NoSuchMethodError ignored) {
                // 不正なセレクタ、またはセレクタ未対応のサーバー
            }
        } else {
            Player player = server.getPlayerExact(input);
            if (player != null) result.add(BukkitActor.of(player));
        }
        return result;
    }
}
