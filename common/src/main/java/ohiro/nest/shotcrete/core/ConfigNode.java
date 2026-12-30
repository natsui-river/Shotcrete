package ohiro.nest.shotcrete.core;

import java.util.List;
import java.util.Set;

/** YAML などの設定データ。キーは "." 区切り。実装はローダー側で用意する。 */
public interface ConfigNode {
    /** 下位を含むすべてのキー */
    Set<String> keys();
    /** 直下のキー。セクションがなければ空 */
    Set<String> childKeys(String path);
    boolean isSection(String key);
    boolean isSet(String key);
    Object get(String key);
    void set(String key, Object value);
    int getInt(String key, int def);
    double getDouble(String key);
    boolean getBoolean(String key, boolean def);
    String getString(String key);
    List<String> getStringList(String key);
}
