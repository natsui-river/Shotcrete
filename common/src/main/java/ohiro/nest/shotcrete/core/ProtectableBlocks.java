package ohiro.nest.shotcrete.core;

/** 保護できるブロックを名前で判定する */
public final class ProtectableBlocks {

    private ProtectableBlocks() {}

    public static boolean isProtectable(String name, boolean advanced) {
        // 通常モード：落下する砂・砂利（名前の部分一致だと砂岩なども含むため完全一致で判定）
        if (name.equals("SAND") || name.equals("RED_SAND") || name.equals("GRAVEL")
                || name.equals("SUSPICIOUS_SAND") || name.equals("SUSPICIOUS_GRAVEL")) return true;
        if (advanced) {
            if (name.equals("ANVIL") || name.equals("CHIPPED_ANVIL") || name.equals("DAMAGED_ANVIL")) return true;
            if (name.equals("DRAGON_EGG")) return true;
            if (name.endsWith("CONCRETE_POWDER")) return true;
            if (name.equals("SCAFFOLDING")) return true;
        }
        return false;
    }
}
