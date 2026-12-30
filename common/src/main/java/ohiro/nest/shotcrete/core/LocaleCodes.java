package ohiro.nest.shotcrete.core;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/** 言語コードと、メッセージの置き換え。 */
public final class LocaleCodes {

    public static final String FALLBACK = "en";
    /** 同梱言語を追加するときは messages_XX.yml を追加し、ここにも追記する */
    public static final List<String> BUNDLED = Collections.unmodifiableList(
            Arrays.asList("de", "en", "es", "fr", "ja", "ko", "pt", "ru", "zh"));
    private static final Pattern CODE = Pattern.compile("[a-z]{2,3}([_-][a-z0-9]+)?");

    private LocaleCodes() {}

    public static boolean isValid(String code) {
        return code != null && CODE.matcher(code).matches();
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
