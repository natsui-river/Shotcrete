package ohiro.nest.shotcrete.core;

import java.util.UUID;

public interface ProtectionWorld {
    String typeName(BlockKey pos);

    void placeBlock(BlockKey pos, String typeName);

    void mark(BlockKey pos);

    void unmark(BlockKey pos);

    void runAt(BlockKey pos, Runnable task);

    boolean isLoaded(BlockKey pos);

    boolean allowProtect(BlockKey pos, UUID playerId, Object pluginOwner);
}
