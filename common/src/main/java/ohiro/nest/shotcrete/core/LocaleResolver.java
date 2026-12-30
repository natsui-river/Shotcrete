package ohiro.nest.shotcrete.core;

import java.util.function.Predicate;

/** プレイヤーに使う言語を決める。 */
public final class LocaleResolver {

    private LocaleResolver() {}

    /** 優先順位: 手動設定 > クライアント > サーバー設定 > JVM > "en" */
    public static String resolve(String manual, String clientLocale, String serverLocale,
                                 String jvmLocale, Predicate<String> supported) {
        if (manual != null) return manual;

        String client = languageCode(clientLocale);
        if (supported.test(client)) return client;

        if (!"auto".equalsIgnoreCase(serverLocale) && supported.test(serverLocale)) return serverLocale;

        if (supported.test(jvmLocale)) return jvmLocale;

        return "en";
    }

    /** "ja_jp" などから "ja" を取り出す */
    private static String languageCode(String locale) {
        if (locale == null || locale.isEmpty()) return "";
        return locale.split("[_\\-]")[0].toLowerCase();
    }
}
