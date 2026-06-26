package org.uscope.oracle;

import org.uscope.core.path.Path;

public record ShortestPathResult(boolean found, double cost, Path path) {
    public static ShortestPathResult notFound() {
        return new ShortestPathResult(false, Double.POSITIVE_INFINITY, null);
    }
}
