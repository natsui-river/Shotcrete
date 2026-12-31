package ohiro.nest.shotcrete.core;

import java.util.function.Predicate;

/** プレイヤーに使う言語を決める。 */
public final class LocaleResolver {

    private LocaleResolver() {}

    /** 優先順位: 手動設定 > クライアント > サーバー設定 > JVM > "en" */
    public static String resolve(String manual, String clientLocale, String serverLocale,
                                 String jvmLocale, Predicate<String> supported) {
        if (manual != null) return manual;

        String client = LocaleCodes.normalize(clientLocale);
        if (supported.test(client)) return client;

        if (!"auto".equalsIgnoreCase(serverLocale)) {
            if (supported.test(serverLocale)) return serverLocale;
            String server = LocaleCodes.normalize(serverLocale);
            if (supported.test(server)) return server;
        }

        String jvm = LocaleCodes.normalize(jvmLocale);
        if (supported.test(jvm)) return jvm;

        return "en";
    }
}
