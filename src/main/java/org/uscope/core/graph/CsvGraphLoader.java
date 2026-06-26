package org.uscope.core.graph;

import org.uscope.core.function.ConstantFunction;
import org.uscope.core.function.ConstantInterval;
import org.uscope.core.function.PiecewiseConstantFunction;
import org.uscope.core.function.PiecewiseLinearFunction;
import org.uscope.core.function.SamplePoint;
import org.uscope.core.function.TimeFunction;
import org.uscope.core.metric.MetricId;
import org.uscope.runtime.SimpleJson;
import org.uscope.runtime.TextFiles;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CsvGraphLoader implements GraphLoader {
    @Override
    public Graph load(Path nodesPath, Path edgesPath) throws IOException {
        return load(new GraphLoadConfig(nodesPath, edgesPath, null, null));
    }

    public Graph load(GraphLoadConfig config) throws IOException {
        List<Node> nodes = readNodes(config.nodesPath());
        List<Edge> edges = readEdges(config.edgesPath());
        if (config.travelTimeFunctionsPath() != null) {
            applyJsonlFunctions(edges, config.travelTimeFunctionsPath(), MetricId.TRAVEL_TIME, "travel_time_breakpoints");
        }
        if (config.scoreFunctionsPath() != null) {
            applyJsonlFunctions(edges, config.scoreFunctionsPath(), MetricId.SCORE, "score_intervals");
        }
        return new Graph(nodes, edges);
    }

    public Graph loadFromManifest(Path manifestPath) throws IOException {
        var manifest = SimpleJson.parseObject(manifestPath);
        Path base = manifestPath.getParent() == null ? Path.of(".") : manifestPath.getParent();
        Path nodes = resolveFirstExisting(base, manifest, "nodes", "nodesPath", "nodes_file");
        Path edges = resolveFirstExisting(base, manifest, "edges", "edgesPath", "edges_static", "edges_file");
        Path travel = resolveOptional(base, manifest, "travelTimeFunctions", "travel_time_functions", "travel_time", "travelTime");
        Path score = resolveOptional(base, manifest, "scoreFunctions", "score_functions", "score");
        if (nodes == null && manifest.containsKey("output_files")) {
            nodes = base.resolve("nodes.csv.gz");
        }
        if (edges == null && manifest.containsKey("output_files")) {
            edges = base.resolve("edges_static.csv.gz");
        }
        if (travel == null && manifest.containsKey("output_files")) {
            travel = base.resolve("travel_time_functions.jsonl.gz");
        }
        if (score == null && manifest.containsKey("output_files")) {
            score = base.resolve("score_functions.jsonl.gz");
        }
        if (nodes == null || edges == null) {
            throw new IllegalArgumentException("Graph manifest must define nodes and edges paths.");
        }
        return load(new GraphLoadConfig(nodes, edges, travel, score));
    }

    private Graph loadStatic(Path nodesPath, Path edgesPath) throws IOException {
        List<Node> nodes = readNodes(nodesPath);
        List<Edge> edges = readEdges(edgesPath);
        return new Graph(nodes, edges);
    }

    private List<Node> readNodes(Path path) throws IOException {
        try (var reader = TextFiles.reader(path)) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new IllegalArgumentException("Node CSV is empty: " + path);
            }
            List<String> header = parseCsvLine(headerLine);
            int idCol = requireAny(header, path, "node_id", "id");
            int xCol = requireAny(header, path, "x", "lon", "longitude");
            int yCol = requireAny(header, path, "y", "lat", "latitude");
            var nodes = new ArrayList<Node>();
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                List<String> row = parseCsvLine(line);
                long id = parseLong(cell(row, idCol, path, lineNumber), path, lineNumber, header.get(idCol));
                double x = parseDouble(cell(row, xCol, path, lineNumber), path, lineNumber, header.get(xCol));
                double y = parseDouble(cell(row, yCol, path, lineNumber), path, lineNumber, header.get(yCol));
                nodes.add(new Node(id, x, y));
            }
            return nodes;
        }
    }

    private List<Edge> readEdges(Path path) throws IOException {
        try (var reader = TextFiles.reader(path)) {
            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new IllegalArgumentException("Edge CSV is empty: " + path);
            }
            List<String> header = parseCsvLine(headerLine);
            int idCol = requireAny(header, path, "arc_id", "edge_id", "id");
            int fromCol = requireAny(header, path, "u", "from", "source");
            int toCol = requireAny(header, path, "v", "to", "target");
            var edges = new ArrayList<Edge>();
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                List<String> row = parseCsvLine(line);
                long id = parseLong(cell(row, idCol, path, lineNumber), path, lineNumber, header.get(idCol));
                long from = parseLong(cell(row, fromCol, path, lineNumber), path, lineNumber, header.get(fromCol));
                long to = parseLong(cell(row, toCol, path, lineNumber), path, lineNumber, header.get(toCol));
                EdgeAttributes attributes = EdgeAttributes.empty();
                for (int i = 0; i < header.size(); i++) {
                    if (i == idCol || i == fromCol || i == toCol) {
                        continue;
                    }
                    String rawName = header.get(i).trim();
                    String value = i < row.size() ? row.get(i).trim() : "";
                    if (rawName.isBlank() || value.isBlank()) {
                        continue;
                    }
                    MetricId metric = metricFromColumn(rawName);
                    TimeFunction function = parseMetricFunction(rawName, value, path, lineNumber);
                    attributes = attributes.with(metric, function);
                }
                edges.add(new Edge(id, from, to, attributes));
            }
            return edges;
        }
    }

    private void applyJsonlFunctions(List<Edge> edges, Path path, MetricId metric, String fieldName) throws IOException {
        if (!java.nio.file.Files.exists(path)) {
            return;
        }
        var indexById = new HashMap<Long, Integer>(Math.max(16, edges.size() * 2));
        for (int i = 0; i < edges.size(); i++) {
            indexById.put(edges.get(i).id(), i);
        }
        try (var reader = TextFiles.reader(path)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                Map<String, Object> object;
                try {
                    object = SimpleJson.parseObject(line);
                } catch (IllegalArgumentException ex) {
                    throw new IllegalArgumentException("Malformed JSONL at " + path + ":" + lineNumber + ": " + ex.getMessage(), ex);
                }
                long arcId = SimpleJson.longValue(object, "arc_id", SimpleJson.longValue(object, "id", -1L));
                Integer index = indexById.get(arcId);
                if (index == null) {
                    continue;
                }
                Object raw = object.get(fieldName);
                if (raw == null) {
                    continue;
                }
                TimeFunction function = metric.equals(MetricId.SCORE)
                        ? parseIntervals(SimpleJson.asList(raw, fieldName), path, lineNumber)
                        : parseBreakpoints(SimpleJson.asList(raw, fieldName), path, lineNumber);
                Edge edge = edges.get(index);
                EdgeAttributes attrs = edge.attributes().with(metric, function);
                edges.set(index, new Edge(edge.id(), edge.from(), edge.to(), attrs));
            }
        }
    }

    private PiecewiseLinearFunction parseBreakpoints(List<Object> rows, Path path, int lineNumber) {
        var points = new ArrayList<SamplePoint>();
        for (Object rowObject : rows) {
            List<Object> row = SimpleJson.asList(rowObject, "breakpoint");
            if (row.size() < 2) {
                throw new IllegalArgumentException("Expected [time,value] at " + path + ":" + lineNumber);
            }
            points.add(new SamplePoint(SimpleJson.asDouble(row.get(0), "breakpoint time"), SimpleJson.asDouble(row.get(1), "breakpoint value")));
        }
        return new PiecewiseLinearFunction(points);
    }

    private PiecewiseConstantFunction parseIntervals(List<Object> rows, Path path, int lineNumber) {
        var intervals = new ArrayList<ConstantInterval>();
        for (Object rowObject : rows) {
            List<Object> row = SimpleJson.asList(rowObject, "interval");
            if (row.size() < 3) {
                throw new IllegalArgumentException("Expected [start,end,value] at " + path + ":" + lineNumber);
            }
            intervals.add(new ConstantInterval(
                    SimpleJson.asDouble(row.get(0), "interval start"),
                    SimpleJson.asDouble(row.get(1), "interval end"),
                    SimpleJson.asDouble(row.get(2), "interval value")));
        }
        return new PiecewiseConstantFunction(intervals);
    }

    private TimeFunction parseMetricFunction(String header, String rawValue, Path path, int lineNumber) {
        String value = rawValue.trim();
        try {
            return new ConstantFunction(Double.parseDouble(value));
        } catch (NumberFormatException ignored) {
            // Function-valued cells are parsed below.
        }
        String type = "linear";
        String payload = value;
        if (value.contains("|")) {
            String[] parts = value.split("\\|", 2);
            type = parts[0];
            payload = parts[1];
        } else if (header.contains(":")) {
            String[] parts = header.split(":");
            if (parts.length >= 2) {
                type = parts[1];
            }
        } else if (value.contains(":") && value.indexOf(':') < value.indexOf(';')) {
            String[] parts = value.split(":", 2);
            type = parts[0];
            payload = parts[1];
        }
        try {
            if (isConstantType(type)) {
                return parseCellPiecewiseConstant(payload);
            }
            return parseCellPiecewiseLinear(payload);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("Malformed function cell at " + path + ":" + lineNumber + " column " + header + ": " + rawValue, ex);
        }
    }

    private static boolean isConstantType(String type) {
        String normalized = type.toLowerCase(Locale.ROOT).replace("-", "_");
        return normalized.contains("constant") || normalized.equals("pc") || normalized.equals("pwc");
    }

    private static PiecewiseLinearFunction parseCellPiecewiseLinear(String payload) {
        var points = new ArrayList<SamplePoint>();
        for (String token : payload.split(";")) {
            if (token.isBlank()) {
                continue;
            }
            String[] pair = token.trim().split(":");
            if (pair.length != 2) {
                throw new IllegalArgumentException("Expected t:value token, got " + token);
            }
            points.add(new SamplePoint(Double.parseDouble(pair[0]), Double.parseDouble(pair[1])));
        }
        return new PiecewiseLinearFunction(points);
    }

    private static PiecewiseConstantFunction parseCellPiecewiseConstant(String payload) {
        var intervals = new ArrayList<ConstantInterval>();
        for (String token : payload.split(";")) {
            if (token.isBlank()) {
                continue;
            }
            String[] parts = token.trim().split(":");
            if (parts.length == 2) {
                double start = Double.parseDouble(parts[0]);
                double value = Double.parseDouble(parts[1]);
                intervals.add(new ConstantInterval(start, start + 1.0, value));
            } else if (parts.length == 3) {
                intervals.add(new ConstantInterval(
                        Double.parseDouble(parts[0]),
                        Double.parseDouble(parts[1]),
                        Double.parseDouble(parts[2])));
            } else {
                throw new IllegalArgumentException("Expected start:end:value token, got " + token);
            }
        }
        return new PiecewiseConstantFunction(intervals);
    }

    private static MetricId metricFromColumn(String rawName) {
        String name = rawName;
        if (name.contains(":")) {
            name = name.substring(0, name.indexOf(':'));
        }
        if (name.equalsIgnoreCase("base_travel_time")) {
            return MetricId.TRAVEL_TIME;
        }
        return MetricId.of(name);
    }

    private static int requireAny(List<String> header, Path path, String... names) {
        int index = findAny(header, names);
        if (index < 0) {
            throw new IllegalArgumentException("Missing required column " + String.join("/", names) + " in " + path);
        }
        return index;
    }

    private static int findAny(List<String> header, String... names) {
        for (String name : names) {
            for (int i = 0; i < header.size(); i++) {
                if (header.get(i).trim().equalsIgnoreCase(name)) {
                    return i;
                }
            }
        }
        return -1;
    }

    private static String cell(List<String> row, int index, Path path, int lineNumber) {
        if (index >= row.size()) {
            throw new IllegalArgumentException("Missing cell " + index + " at " + path + ":" + lineNumber);
        }
        return row.get(index);
    }

    private static long parseLong(String raw, Path path, int lineNumber, String column) {
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid integer at " + path + ":" + lineNumber + " column " + column + ": " + raw, ex);
        }
    }

    private static double parseDouble(String raw, Path path, int lineNumber, String column) {
        try {
            return Double.parseDouble(raw.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid number at " + path + ":" + lineNumber + " column " + column + ": " + raw, ex);
        }
    }

    private static List<String> parseCsvLine(String line) {
        var cells = new ArrayList<String>();
        var cell = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    cell.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == ',' && !quoted) {
                cells.add(cell.toString());
                cell.setLength(0);
            } else {
                cell.append(c);
            }
        }
        cells.add(cell.toString());
        return cells;
    }

    private static Path resolveFirstExisting(Path base, Map<String, Object> object, String... keys) {
        Path path = resolveOptional(base, object, keys);
        if (path == null) {
            return null;
        }
        return path;
    }

    private static Path resolveOptional(Path base, Map<String, Object> object, String... keys) {
        for (String key : keys) {
            Object value = object.get(key);
            if (value instanceof String s && !s.isBlank()) {
                return base.resolve(s).normalize();
            }
        }
        Object inputFiles = object.get("input_files");
        if (inputFiles instanceof Map<?, ?> map) {
            for (String key : keys) {
                Object value = map.get(key);
                if (value instanceof String s && !s.isBlank()) {
                    return base.resolve(s).normalize();
                }
            }
        }
        return null;
    }
}
