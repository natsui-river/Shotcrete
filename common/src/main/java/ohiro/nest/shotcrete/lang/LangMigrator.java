package ohiro.nest.shotcrete.lang;

import ohiro.nest.shotcrete.core.ConfigNode;
import ohiro.nest.shotcrete.core.LangMigration;
import ohiro.nest.shotcrete.platform.ConfigFile;
import ohiro.nest.shotcrete.platform.Platform;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** 言語ファイルの読み書き。更新内容は LangMigration が決める。 */
public class LangMigrator {

    private final Platform platform;

    public LangMigrator(Platform platform) {
        this.platform = platform;
    }

    public boolean migrateIfNeeded(String locale) {
        String fileName = "messages_" + locale + ".yml";
        File file = new File(platform.dataFolder(), fileName);
        ConfigFile latest = platform.readResource(fileName);
        if (!file.exists() || latest == null) return false;

        ConfigFile data;
        try {
            data = platform.loadYamlStrict(file);
        } catch (IOException e) {
            // 壊れたファイルを上書きして内容を失わないようにする
            platform.logger().warning(fileName + " を読み込めないため更新しません: " + e.getMessage());
            return false;
        }
        int current = data.getInt("lang-version", 0);
        int target = latest.getInt("lang-version", 0);
        if (current >= target) return false;

        LangMigration.apply(data, latest, readHistory(fileName, target));

        try {
            data.save(file);
            platform.logger().info(fileName + " を v" + current + " → v" + target + " へ更新しました。");
            return true;
        } catch (IOException e) {
            platform.logger().severe(fileName + " の保存に失敗しました: " + e.getMessage());
            return false;
        }
    }

    /** JAR 内にある過去の版の言語ファイル。欠けている版は飛ばす */
    private List<ConfigNode> readHistory(String fileName, int target) {
        List<ConfigNode> history = new ArrayList<>();
        for (int version = 1; version < target; version++) {
            ConfigFile old = platform.readResource("lang-history/v" + version + "/" + fileName);
            if (old != null) history.add(old);
        }
        return history;
    }
}
