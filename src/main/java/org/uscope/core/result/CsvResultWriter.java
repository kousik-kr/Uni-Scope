package org.uscope.core.result;

import org.uscope.runtime.TextFiles;

import java.io.IOException;
import java.nio.file.Path;
import java.util.StringJoiner;

public final class CsvResultWriter {
    public void write(SolverResult result, Path path) throws IOException {
        try (var writer = TextFiles.writer(path)) {
            writer.write("status,engine,rank,utility,departureTime,arrivalTime,travelTime,edgeCount,edgeIds,nodeIds");
            writer.newLine();
            if (result.routes().isEmpty()) {
                writer.write(csv(result.status().name()) + "," + csv(result.engine()) + ",,,,,,,,");
                writer.newLine();
                return;
            }
            for (var route : result.routes()) {
                var row = new StringJoiner(",");
                row.add(csv(result.status().name()));
                row.add(csv(route.engine()));
                row.add(String.valueOf(route.rank()));
                row.add(String.valueOf(route.utility()));
                row.add(String.valueOf(route.evaluation().departureTime()));
                row.add(String.valueOf(route.evaluation().arrivalTime()));
                row.add(String.valueOf(route.evaluation().travelTime()));
                row.add(String.valueOf(route.path().edgeCount()));
                row.add(csv(route.path().edgeIds().toString()));
                row.add(csv(route.path().nodeIds().toString()));
                writer.write(row.toString());
                writer.newLine();
            }
        }
    }

    private static String csv(String value) {
        String v = value == null ? "" : value;
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }
}
