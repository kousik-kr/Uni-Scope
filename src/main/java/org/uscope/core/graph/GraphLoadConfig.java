package org.uscope.core.graph;

import java.nio.file.Path;

public record GraphLoadConfig(Path nodesPath, Path edgesPath, Path travelTimeFunctionsPath, Path scoreFunctionsPath) {
}
