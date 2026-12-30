package ohiro.nest.shotcrete.platform;

import java.io.File;
import java.io.IOException;
import java.util.logging.Logger;

public interface Platform {

    Logger logger();

    File dataFolder();

    boolean hasResource(String path);

    ConfigFile readResource(String path);

    void saveResource(String path);

    ConfigFile loadYaml(File file);

    ConfigFile loadYamlStrict(File file) throws IOException;

    ConfigFile newYaml();

    String colorize(String text);
}
