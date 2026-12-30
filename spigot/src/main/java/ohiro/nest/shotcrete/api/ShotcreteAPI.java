package ohiro.nest.shotcrete.api;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/**
 * 他プラグイン向けの公開 API。ServicesManager から取得する。
 * Folia では、対象のプレイヤー／ブロックを担当するリージョンのスレッドから呼ぶこと。
 */
public interface ShotcreteAPI {

    ShotcreteMode getMode(Player player);

    /** OFF にすると、そのプレイヤーが持ち主の保護は解除される。 */
    void setMode(Player player, ShotcreteMode mode);

    /**
     * プラグインを持ち主としてブロックを保護する。プレイヤーの退出では外れない。
     * サーバー再起動、または owner の無効化で外れる（保存はしない）。
     *
     * @return 保護された（または保護済み）なら true。対象外のブロックや、イベントがキャンセルされた場合は false
     */
    boolean protect(Plugin owner, Block block);

    /**
     * owner の保護だけを解除する。他の持ち主がいれば保護は残る。
     * 解除しただけでは落下せず、次のブロック更新で落下する。
     *
     * @return 解除した場合 true
     */
    boolean unprotect(Plugin owner, Block block);

    /** owner が持ち主の保護をすべて解除する。 */
    void unprotectAll(Plugin owner);

    boolean isProtected(Block block);
}
