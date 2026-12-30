package ohiro.nest.shotcrete;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

/**
 * 旧名（shotcrete）のデータフォルダを新名（Shotcrete）へ改名する。
 * 大文字小文字を区別しないファイルシステムに対応するため、実際の名前一覧で判定し、
 * 一時名を経由して改名する。中身の結合・上書き・削除は行わない。
 */
public final class DataFolderMigrator {

    private static final String OLD_NAME = "shotcrete";

    private DataFolderMigrator() {}

    /** @return 起動を続けてよい場合 true */
    public static boolean migrate(File dataFolder, Logger log) {
        File parent = dataFolder.getAbsoluteFile().getParentFile();
        String newName = dataFolder.getName();
        File oldDir = new File(parent, OLD_NAME);
        File tempDir = new File(parent, newName + ".migrating");

        List<String> names = list(parent);
        try {
            // 前回の改名が途中で止まっていた場合は完了させる
            if (names.contains(tempDir.getName()) && !names.contains(newName)) {
                Files.move(tempDir.toPath(), dataFolder.toPath());
                log.info("中断していたデータフォルダの移行を完了しました。");
                names = list(parent);
            }
            if (names.contains(tempDir.getName())) {
                log.warning(tempDir.getName() + " が残っています。中身を確認してください。");
            }
            if (!names.contains(OLD_NAME) || !oldDir.isDirectory()) return true;
            if (names.contains(newName)) {
                log.warning(OLD_NAME + " と " + newName + " の両方があります。" + newName
                        + " を使用します。" + OLD_NAME + " は変更しません。");
                return true;
            }
            if (names.contains(tempDir.getName())) return false;

            Files.move(oldDir.toPath(), tempDir.toPath());
            Files.move(tempDir.toPath(), dataFolder.toPath());
            log.info("データフォルダを " + OLD_NAME + " から " + newName + " へ移行しました。");
            return true;
        } catch (IOException e) {
            log.severe("データフォルダの移行に失敗しました: " + e);
            // 2段階目で失敗した場合は元の名前に戻す
            if (tempDir.isDirectory() && !oldDir.exists()) tempDir.renameTo(oldDir);
            // 大文字小文字を区別しない環境では、旧フォルダがそのまま読める
            if (dataFolder.isDirectory()) return true;
            log.severe("サーバーを停止し、plugins 内のフォルダ名を " + newName + " に変更してください。");
            return false;
        }
    }

    private static List<String> list(File dir) {
        String[] names = dir.list();
        return Arrays.asList(names == null ? new String[0] : names);
    }
}
