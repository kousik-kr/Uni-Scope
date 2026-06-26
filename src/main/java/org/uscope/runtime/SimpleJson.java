package org.uscope.runtime;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SimpleJson {
    private SimpleJson() {
    }

    public static Object parse(String text) {
        return new Parser(text).parse();
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseObject(String text) {
        Object value = parse(text);
        if (!(value instanceof Map<?, ?>)) {
            throw new IllegalArgumentException("Expected JSON object at document root.");
        }
        return (Map<String, Object>) value;
    }

    public static Map<String, Object> parseObject(Path path) throws IOException {
        return parseObject(TextFiles.readString(path));
    }

    public static String toJson(Object value, boolean pretty) {
        var writer = new Writer(pretty);
        writer.writeValue(value, 0);
        return writer.out.toString();
    }

    public static String toJson(Object value) {
        return toJson(value, false);
    }

    public static String string(Map<String, Object> map, String key, String defaultValue) {
        Object value = map.get(key);
        return value == null ? defaultValue : String.valueOf(value);
    }

    public static long longValue(Map<String, Object> map, String key, long defaultValue) {
        Object value = map.get(key);
        return value == null ? defaultValue : asLong(value, key);
    }

    public static double doubleValue(Map<String, Object> map, String key, double defaultValue) {
        Object value = map.get(key);
        return value == null ? defaultValue : asDouble(value, key);
    }

    public static boolean booleanValue(Map<String, Object> map, String key, boolean defaultValue) {
        Object value = map.get(key);
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Boolean b) {
            return b;
        }
        return Boolean.parseBoolean(String.valueOf(value));
    }

    public static double asDouble(Object value, String context) {
        if (value instanceof Number n) {
            return n.doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Expected numeric value for " + context + ", got " + value, ex);
        }
    }

    public static long asLong(Object value, String context) {
        if (value instanceof Number n) {
            return n.longValue();
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Expected integer value for " + context + ", got " + value, ex);
        }
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> asObject(Object value, String context) {
        if (value instanceof Map<?, ?>) {
            return (Map<String, Object>) value;
        }
        throw new IllegalArgumentException("Expected JSON object for " + context + ".");
    }

    @SuppressWarnings("unchecked")
    public static List<Object> asList(Object value, String context) {
        if (value instanceof List<?>) {
            return (List<Object>) value;
        }
        throw new IllegalArgumentException("Expected JSON array for " + context + ".");
    }

    private static final class Parser {
        private final String text;
        private int pos;

        private Parser(String text) {
            this.text = text;
        }

        private Object parse() {
            skipWhitespace();
            Object value = parseValue();
            skipWhitespace();
            if (pos != text.length()) {
                throw error("Unexpected trailing content");
            }
            return value;
        }

        private Object parseValue() {
            skipWhitespace();
            if (pos >= text.length()) {
                throw error("Unexpected end of input");
            }
            char c = text.charAt(pos);
            return switch (c) {
                case '{' -> parseObject();
                case '[' -> parseArray();
                case '"' -> parseString();
                case 't' -> readLiteral("true", Boolean.TRUE);
                case 'f' -> readLiteral("false", Boolean.FALSE);
                case 'n' -> readLiteral("null", null);
                default -> parseNumber();
            };
        }

        private Map<String, Object> parseObject() {
            expect('{');
            var map = new LinkedHashMap<String, Object>();
            skipWhitespace();
            if (peek('}')) {
                pos++;
                return map;
            }
            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                expect(':');
                Object value = parseValue();
                map.put(key, value);
                skipWhitespace();
                if (peek('}')) {
                    pos++;
                    return map;
                }
                expect(',');
            }
        }

        private List<Object> parseArray() {
            expect('[');
            var list = new ArrayList<Object>();
            skipWhitespace();
            if (peek(']')) {
                pos++;
                return list;
            }
            while (true) {
                list.add(parseValue());
                skipWhitespace();
                if (peek(']')) {
                    pos++;
                    return list;
                }
                expect(',');
            }
        }

        private String parseString() {
            expect('"');
            var builder = new StringBuilder();
            while (pos < text.length()) {
                char c = text.charAt(pos++);
                if (c == '"') {
                    return builder.toString();
                }
                if (c == '\\') {
                    if (pos >= text.length()) {
                        throw error("Unterminated escape sequence");
                    }
                    char esc = text.charAt(pos++);
                    switch (esc) {
                        case '"' -> builder.append('"');
                        case '\\' -> builder.append('\\');
                        case '/' -> builder.append('/');
                        case 'b' -> builder.append('\b');
                        case 'f' -> builder.append('\f');
                        case 'n' -> builder.append('\n');
                        case 'r' -> builder.append('\r');
                        case 't' -> builder.append('\t');
                        case 'u' -> {
                            if (pos + 4 > text.length()) {
                                throw error("Bad unicode escape");
                            }
                            String hex = text.substring(pos, pos + 4);
                            builder.append((char) Integer.parseInt(hex, 16));
                            pos += 4;
                        }
                        default -> throw error("Unsupported escape sequence: \\" + esc);
                    }
                } else {
                    builder.append(c);
                }
            }
            throw error("Unterminated string");
        }

        private Object parseNumber() {
            int start = pos;
            if (peek('-')) {
                pos++;
            }
            readDigits();
            boolean fractional = false;
            if (peek('.')) {
                fractional = true;
                pos++;
                readDigits();
            }
            if (peek('e') || peek('E')) {
                fractional = true;
                pos++;
                if (peek('+') || peek('-')) {
                    pos++;
                }
                readDigits();
            }
            if (start == pos) {
                throw error("Expected JSON value");
            }
            String token = text.substring(start, pos);
            try {
                if (fractional) {
                    return Double.parseDouble(token);
                }
                return Long.parseLong(token);
            } catch (NumberFormatException ex) {
                throw error("Invalid number: " + token);
            }
        }

        private void readDigits() {
            int start = pos;
            while (pos < text.length() && Character.isDigit(text.charAt(pos))) {
                pos++;
            }
            if (start == pos) {
                throw error("Expected digit");
            }
        }

        private Object readLiteral(String literal, Object value) {
            if (!text.startsWith(literal, pos)) {
                throw error("Expected " + literal);
            }
            pos += literal.length();
            return value;
        }

        private void skipWhitespace() {
            while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
                pos++;
            }
        }

        private boolean peek(char c) {
            return pos < text.length() && text.charAt(pos) == c;
        }

        private void expect(char c) {
            if (!peek(c)) {
                throw error("Expected '" + c + "'");
            }
            pos++;
        }

        private IllegalArgumentException error(String message) {
            return new IllegalArgumentException(message + " at character " + pos);
        }
    }

    private static final class Writer {
        private final boolean pretty;
        private final StringBuilder out = new StringBuilder();

        private Writer(boolean pretty) {
            this.pretty = pretty;
        }

        private void writeValue(Object value, int indent) {
            if (value == null) {
                out.append("null");
            } else if (value instanceof String s) {
                writeString(s);
            } else if (value instanceof Number || value instanceof Boolean) {
                out.append(formatScalar(value));
            } else if (value instanceof Map<?, ?> map) {
                writeMap(map, indent);
            } else if (value instanceof Collection<?> collection) {
                writeCollection(collection, indent);
            } else if (value.getClass().isArray()) {
                int length = java.lang.reflect.Array.getLength(value);
                var list = new ArrayList<Object>(length);
                for (int i = 0; i < length; i++) {
                    list.add(java.lang.reflect.Array.get(value, i));
                }
                writeCollection(list, indent);
            } else {
                writeString(String.valueOf(value));
            }
        }

        private String formatScalar(Object value) {
            if (value instanceof Double d) {
                if (d.isNaN() || d.isInfinite()) {
                    return "null";
                }
            }
            if (value instanceof Float f) {
                if (f.isNaN() || f.isInfinite()) {
                    return "null";
                }
            }
            return String.valueOf(value);
        }

        private void writeMap(Map<?, ?> map, int indent) {
            out.append('{');
            boolean first = true;
            for (var entry : map.entrySet()) {
                if (!first) {
                    out.append(',');
                }
                newline(indent + 2);
                writeString(String.valueOf(entry.getKey()));
                out.append(pretty ? ": " : ":");
                writeValue(entry.getValue(), indent + 2);
                first = false;
            }
            if (!map.isEmpty()) {
                newline(indent);
            }
            out.append('}');
        }

        private void writeCollection(Collection<?> collection, int indent) {
            out.append('[');
            boolean first = true;
            for (Object item : collection) {
                if (!first) {
                    out.append(',');
                }
                newline(indent + 2);
                writeValue(item, indent + 2);
                first = false;
            }
            if (!collection.isEmpty()) {
                newline(indent);
            }
            out.append(']');
        }

        private void writeString(String s) {
            out.append('"');
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                switch (c) {
                    case '"' -> out.append("\\\"");
                    case '\\' -> out.append("\\\\");
                    case '\b' -> out.append("\\b");
                    case '\f' -> out.append("\\f");
                    case '\n' -> out.append("\\n");
                    case '\r' -> out.append("\\r");
                    case '\t' -> out.append("\\t");
                    default -> {
                        if (c < 0x20) {
                            out.append(String.format("\\u%04x", (int) c));
                        } else {
                            out.append(c);
                        }
                    }
                }
            }
            out.append('"');
        }

        private void newline(int indent) {
            if (!pretty) {
                return;
            }
            out.append('\n');
            out.append(" ".repeat(Math.max(0, indent)));
        }
    }
}
