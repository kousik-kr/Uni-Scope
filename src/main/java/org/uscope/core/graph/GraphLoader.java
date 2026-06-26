package org.uscope.core.graph;

import java.io.IOException;
import java.nio.file.Path;

public interface GraphLoader {
    Graph load(Path nodesPath, Path edgesPath) throws IOException;
}
