package ohiro.nest.shotcrete.lang;

import ohiro.nest.shotcrete.core.LocaleResolver;
import ohiro.nest.shotcrete.core.LocaleStore;
import ohiro.nest.shotcrete.platform.CommandActor;
import ohiro.nest.shotcrete.platform.ConfigFile;
import ohiro.nest.shotcrete.platform.Platform;
import ohiro.nest.shotcrete.platform.PlayerActor;

import java.io.File;
import java.io.IOException;
import java.util.function.Supplier;

/**
 * プレイヤーごとの言語設定を管理するクラス。
 *
 * 言語決定の優先順位:
 *   1. プレイヤーが /shotcrete lang で手動設定した言語（shotcrete_players.yml に保存）
 *   2. クライアントのロケール（Minecraft クライアントの言語設定）
 *   3. サーバーのデフォルト言語（config.yml の language）
 *   4. JVM のデフォルトロケール
 *   5. "en"（最終フォールバック）
 */
public class PlayerLocaleManager {

    private static final String FILE_NAME = "shotcrete_players.yml";

    private final Platform platform;
    private final MessageManager messages;
    private final Supplier<String> configuredLanguage;

    private final LocaleStore store = new LocaleStore();
    private final File file;
    private final ConfigFile config;

    public PlayerLocaleManager(Platform platform, MessageManager messages,
                               Supplier<String> configuredLanguage) {
        this.platform = platform;
        this.messages = messages;
        this.configuredLanguage = configuredLanguage;
        this.file = new File(platform.dataFolder(), FILE_NAME);
        // ファイルがなくても config は必要（初回の setLocale で使う）
        this.config = platform.loadYaml(file);
        store.load(config);
    }

    public String resolveLocale(PlayerActor player) {
        return LocaleResolver.resolve(
                store.get(player.uuid()),
                player.locale(),
                configuredLanguage.get(),
                java.util.Locale.getDefault().getLanguage(),
                messages::isSupported);
    }

    public String localeOf(CommandActor actor) {
        return actor instanceof PlayerActor
                ? resolveLocale((PlayerActor) actor)
                : messages.getServerLocale();
    }

    /**
     * プレイヤーの言語を手動設定する。null を渡すと手動設定を解除する。
     *
     * @param player 対象プレイヤー
     * @param locale 言語コード、または null（自動判定に戻す）
     */
    public synchronized void setLocale(PlayerActor player, String locale) {
        store.set(config, player.uuid(), locale);
        save();
    }

    public boolean hasManualLocale(PlayerActor player) {
        return store.get(player.uuid()) != null;
    }

    private void save() {
        try {
            if (!platform.dataFolder().exists()) platform.dataFolder().mkdirs();
            config.save(file);
        } catch (IOException e) {
            platform.logger().severe(FILE_NAME + " の保存に失敗しました: " + e.getMessage());
        }
    }
}
