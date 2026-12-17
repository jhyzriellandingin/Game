package util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Small hand-written JSON reader and writer. No libraries are used.
 * Objects become LinkedHashMap, arrays become ArrayList, whole numbers become Long,
 * other numbers become Double.
 */
public class Json {
    private final String text;
    private int pos;

    private Json(String text) {
        this.text = text;
        this.pos = 0;
    }

    public static Object parse(String text) {
        Json parser;
        Object value;

        parser = new Json(text);
        value = parser.readValue();
        return value;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseObject(String text) {
        return (Map<String, Object>) parse(text);
    }

    private void skipSpace() {
        while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
            pos++;
        }
    }

    private void expect(char wanted) {
        skipSpace();
        if (pos >= text.length() || text.charAt(pos) != wanted) {
            throw new IllegalArgumentException("Expected '" + wanted + "' at position " + pos);
        }
        pos++;
    }

    private Object readValue() {
        char c;

        skipSpace();
        if (pos >= text.length()) {
            throw new IllegalArgumentException("Unexpected end of JSON");
        }
        c = text.charAt(pos);
        if (c == '{') {
            return readObject();
        }
        if (c == '[') {
            return readArray();
        }
        if (c == '"') {
            return readString();
        }
        if (text.startsWith("true", pos)) {
            pos += 4;
            return Boolean.TRUE;
        }
        if (text.startsWith("false", pos)) {
            pos += 5;
            return Boolean.FALSE;
        }
        if (text.startsWith("null", pos)) {
            pos += 4;
            return null;
        }
        return readNumber();
    }

    private Map<String, Object> readObject() {
        Map<String, Object> map = new LinkedHashMap<>();
        String key;
        Object value;

        pos++;
        skipSpace();
        if (text.charAt(pos) == '}') {
            pos++;
            return map;
        }
        while (true) {
            skipSpace();
            key = readString();
            expect(':');
            value = readValue();
            map.put(key, value);
            skipSpace();
            if (text.charAt(pos) == ',') {
                pos++;
            } else {
                expect('}');
                return map;
            }
        }
    }

    private List<Object> readArray() {
        List<Object> list = new ArrayList<>();

        pos++;
        skipSpace();
        if (text.charAt(pos) == ']') {
            pos++;
            return list;
        }
        while (true) {
            list.add(readValue());
            skipSpace();
            if (text.charAt(pos) == ',') {
                pos++;
            } else {
                expect(']');
                return list;
            }
        }
    }

    private String readString() {
        StringBuilder out = new StringBuilder();
        char c;
        char escape;

        skipSpace();
        if (text.charAt(pos) != '"') {
            throw new IllegalArgumentException("Expected string at position " + pos);
        }
        pos++;
        while (pos < text.length()) {
            c = text.charAt(pos++);
            if (c == '"') {
                return out.toString();
            }
            if (c == '\\') {
                escape = text.charAt(pos++);
                switch (escape) {
                    case 'n': out.append('\n'); break;
                    case 't': out.append('\t'); break;
                    case 'r': out.append('\r'); break;
                    case 'b': out.append('\b'); break;
                    case 'f': out.append('\f'); break;
                    case 'u':
                        out.append((char) Integer.parseInt(text.substring(pos, pos + 4), 16));
                        pos += 4;
                        break;
                    default: out.append(escape);
                }
            } else {
                out.append(c);
            }
        }
        throw new IllegalArgumentException("Unterminated string");
    }

    private Object readNumber() {
        int start = pos;
        String token;

        while (pos < text.length() && "+-0123456789.eE".indexOf(text.charAt(pos)) >= 0) {
            pos++;
        }
        token = text.substring(start, pos);
        if (token.isEmpty()) {
            throw new IllegalArgumentException("Unexpected character at position " + pos);
        }
        if (token.contains(".") || token.contains("e") || token.contains("E")) {
            return Double.valueOf(token);
        }
        return Long.valueOf(token);
    }

    public static String stringify(Object value) {
        StringBuilder out = new StringBuilder();

        write(value, out, 0);
        out.append('\n');
        return out.toString();
    }

    private static void indent(StringBuilder out, int level) {
        for (int i = 0; i < level; i++) {
            out.append("  ");
        }
    }

    @SuppressWarnings("unchecked")
    private static void write(Object value, StringBuilder out, int level) {
        boolean first;

        if (value == null) {
            out.append("null");
        } else if (value instanceof String) {
            writeString((String) value, out);
        } else if (value instanceof Boolean || value instanceof Number) {
            out.append(value.toString());
        } else if (value instanceof Map) {
            Map<String, Object> map = (Map<String, Object>) value;
            if (map.isEmpty()) {
                out.append("{}");
                return;
            }
            out.append("{\n");
            first = true;
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                if (!first) {
                    out.append(",\n");
                }
                first = false;
                indent(out, level + 1);
                writeString(entry.getKey(), out);
                out.append(": ");
                write(entry.getValue(), out, level + 1);
            }
            out.append("\n");
            indent(out, level);
            out.append("}");
        } else if (value instanceof List) {
            List<Object> list = (List<Object>) value;
            if (list.isEmpty()) {
                out.append("[]");
                return;
            }
            out.append("[\n");
            first = true;
            for (Object item : list) {
                if (!first) {
                    out.append(",\n");
                }
                first = false;
                indent(out, level + 1);
                write(item, out, level + 1);
            }
            out.append("\n");
            indent(out, level);
            out.append("]");
        } else {
            writeString(value.toString(), out);
        }
    }

    private static void writeString(String s, StringBuilder out) {
        char c;

        out.append('"');
        for (int i = 0; i < s.length(); i++) {
            c = s.charAt(i);
            switch (c) {
                case '"': out.append("\\\""); break;
                case '\\': out.append("\\\\"); break;
                case '\n': out.append("\\n"); break;
                case '\t': out.append("\\t"); break;
                case '\r': out.append("\\r"); break;
                default:
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
            }
        }
        out.append('"');
    }

    public static String getString(Map<String, Object> map, String key, String fallback) {
        Object value = map.get(key);
        return value == null ? fallback : value.toString();
    }

    public static int getInt(Map<String, Object> map, String key, int fallback) {
        Object value = map.get(key);
        return value instanceof Number ? ((Number) value).intValue() : fallback;
    }

    public static double getDouble(Map<String, Object> map, String key, double fallback) {
        Object value = map.get(key);
        return value instanceof Number ? ((Number) value).doubleValue() : fallback;
    }

    public static boolean getBool(Map<String, Object> map, String key, boolean fallback) {
        Object value = map.get(key);
        return value instanceof Boolean ? (Boolean) value : fallback;
    }

    @SuppressWarnings("unchecked")
    public static List<Object> getList(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value instanceof List ? (List<Object>) value : new ArrayList<>();
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> getMap(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value instanceof Map ? (Map<String, Object>) value : null;
    }

    public static List<String> getStringList(Map<String, Object> map, String key) {
        List<String> result = new ArrayList<>();

        for (Object item : getList(map, key)) {
            result.add(String.valueOf(item));
        }
        return result;
    }
}
