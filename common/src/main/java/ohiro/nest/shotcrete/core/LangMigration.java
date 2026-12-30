package ohiro.nest.shotcrete.core;

import java.util.List;

/**
 * 言語ファイルの更新内容を決める。
 *
 * 不足しているキーを追加し、過去のいずれかの版の既定文のままになっている項目は
 * 現在の既定文に置き換える。管理者が書き換えた文は変更しない。
 *
 * 【メッセージを変更するときの手順】
 *   1. 変更前の messages_*.yml を resources/lang-history/vN/ にコピーする（N は変更前の lang-version）。
 *   2. messages_*.yml を編集して lang-version を 1 上げる。
 * Java 側の変更は不要。過去の版のフォルダは消さずに残す。
 */
public final class LangMigration {

    private LangMigration() {}

    public static void apply(ConfigNode data, ConfigNode latest, List<ConfigNode> history) {
        for (String key : latest.keys()) {
            if (latest.isSection(key)) continue;
            boolean untouched = data.isSet(key) && history.stream()
                    .anyMatch(old -> old.isSet(key) && data.get(key).equals(old.get(key)));
            if (!data.isSet(key) || untouched) {
                data.set(key, latest.get(key));
            }
        }
        data.set("lang-version", latest.getInt("lang-version", 0));
    }
}
