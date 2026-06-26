package org.uscope.runtime;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public final class TextFiles {
    private TextFiles() {
    }

    public static BufferedReader reader(Path path) throws IOException {
        var input = Files.newInputStream(path);
        if (path.toString().endsWith(".gz")) {
            input = new GZIPInputStream(input);
        }
        return new BufferedReader(new java.io.InputStreamReader(input, StandardCharsets.UTF_8));
    }

    public static BufferedWriter writer(Path path) throws IOException {
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        var output = Files.newOutputStream(path);
        if (path.toString().endsWith(".gz")) {
            output = new GZIPOutputStream(output);
        }
        return new BufferedWriter(new java.io.OutputStreamWriter(output, StandardCharsets.UTF_8));
    }

    public static String readString(Path path) throws IOException {
        try (var reader = reader(path)) {
            var builder = new StringBuilder();
            var buffer = new char[8192];
            int n;
            while ((n = reader.read(buffer)) >= 0) {
                builder.append(buffer, 0, n);
            }
            return builder.toString();
        }
    }
}
