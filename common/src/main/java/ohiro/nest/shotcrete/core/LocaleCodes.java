package ohiro.nest.shotcrete.core;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** 言語コードと、メッセージの置き換え。 */
public final class LocaleCodes {

    public static final String FALLBACK = "en";
    /** 同梱言語を追加するときは messages_XX.yml を追加し、ここにも追記する */
    public static final List<String> BUNDLED = Collections.unmodifiableList(
            Arrays.asList(
                    "bg", "cs", "da", "de", "el", "en", "es", "et", "fi", "fr",
                    "ga", "hr", "hu", "id", "is", "it", "ja", "ko", "lt", "lv",
                    "mt", "nl", "no", "pl", "pt", "ro", "ru", "sk", "sl", "sr",
                    "sv", "th", "tr", "uk", "vi", "zh", "zh_tw"));
    private static final Pattern CODE = Pattern.compile("[a-z]{2,3}([_-][a-z0-9]+)?");

    private LocaleCodes() {}

    public static boolean isValid(String code) {
        return code != null && CODE.matcher(code).matches();
    }

    /**
     * クライアントや JVM のロケール表記を、言語ファイルのコードにそろえる。
     * 例: "ja_jp" → "ja"、"zh_HK" → "zh_tw"、"nn_no" → "no"
     */
    public static String normalize(String locale) {
        if (locale == null || locale.isEmpty()) return "";
        List<String> parts = Arrays.asList(locale.toLowerCase(Locale.ROOT).split("[_\\-]"));
        String language = parts.get(0);
        switch (language) {
            case "zh":
                if (parts.contains("#hans") || parts.contains("hans")) return "zh";
                boolean traditional = parts.contains("tw") || parts.contains("hk") || parts.contains("mo")
                        || parts.contains("#hant") || parts.contains("hant");
                return traditional ? "zh_tw" : "zh";
            case "nb":
            case "nn":
                return "no";
            case "in": // 古い Java が返すインドネシア語のコード
                return "id";
            case "false": // config.yml に引用符なしで no と書くと false になる
                return "no";
            default:
                return language;
        }
    }

    /** replacements は "placeholder", "value" の繰り返し */
    public static String replace(String message, String... replacements) {
        if (replacements.length % 2 != 0) return message;
        for (int i = 0; i < replacements.length; i += 2) {
            message = message.replace("{" + replacements[i] + "}", replacements[i + 1]);
        }
        return message;
    }
}
