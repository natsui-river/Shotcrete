package ohiro.nest.shotcrete.platform;

import ohiro.nest.shotcrete.core.ConfigNode;

import java.io.File;
import java.io.IOException;

public interface ConfigFile extends ConfigNode {
    void save(File file) throws IOException;
}
