package org.uscope.core.result;

import org.uscope.runtime.SimpleJson;
import org.uscope.runtime.TextFiles;

import java.io.IOException;
import java.nio.file.Path;

public final class JsonResultWriter {
    public void write(SolverResult result, Path path) throws IOException {
        try (var writer = TextFiles.writer(path)) {
            writer.write(SimpleJson.toJson(result.asMap(), true));
            writer.write(System.lineSeparator());
        }
    }

    public String writeString(SolverResult result) {
        return SimpleJson.toJson(result.asMap(), true);
    }
}
