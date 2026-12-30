package ohiro.nest.shotcrete.core;

import java.util.UUID;

/** ワールドと座標。文字列にしてキーに使う。 */
public final class BlockKey {
    public final UUID world;
    public final int x, y, z;

    private BlockKey(UUID world, int x, int y, int z) {
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public static BlockKey at(UUID world, int x, int y, int z) {
        return new BlockKey(world, x, y, z);
    }

    public static String of(UUID world, int x, int y, int z) {
        return world + ":" + x + ":" + y + ":" + z;
    }

    public BlockKey offset(int dx, int dy, int dz) {
        return new BlockKey(world, x + dx, y + dy, z + dz);
    }

    @Override
    public String toString() {
        return of(world, x, y, z);
    }

    /** @return 形式が違えば null */
    public static BlockKey parse(String key) {
        String[] parts = key.split(":");
        if (parts.length != 4) return null;
        try {
            return new BlockKey(UUID.fromString(parts[0]), Integer.parseInt(parts[1]),
                    Integer.parseInt(parts[2]), Integer.parseInt(parts[3]));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
