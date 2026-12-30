package ohiro.nest.shotcrete.platform;

import java.util.UUID;

public interface PlayerActor extends CommandActor {
    UUID uuid();
    String name();
    String locale();
    boolean isOnline();
}
