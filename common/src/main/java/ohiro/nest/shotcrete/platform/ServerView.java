package ohiro.nest.shotcrete.platform;


import java.util.Collection;
import java.util.List;

public interface ServerView {
    Collection<? extends PlayerActor> onlinePlayers();

    List<? extends PlayerActor> findPlayers(CommandActor sender, String input);
}
