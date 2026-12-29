package com.medicore.web;

import java.util.LinkedHashMap;
import java.util.Map;

/** JSON for flat objects, which is all the register API needs. */
public final class Json {
    private final String text;
    private int at;

    private Json(String text) { this.text = text; }

    public static String quote(String s) {
        StringBuilder out = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            if (c == '"' || c == '\\') out.append('\\').append(c);
            else if (c < 0x20) out.append(String.format("\\u%04x", (int) c));
            else out.append(c);
        }
        return out.append('"').toString();
    }

    public static String object(Map<String, String> values) {
        StringBuilder out = new StringBuilder("{");
        values.forEach((key, value) -> out.append(out.length() > 1 ? "," : "").append(quote(key)).append(':').append(quote(value)));
        return out.append('}').toString();
    }

    /** Parses {"key": "text" or number or true/false}. Nested values are rejected. */
    public static Map<String, String> parse(String text) {
        Json in = new Json(text);
        Map<String, String> values = new LinkedHashMap<>();
        in.expect('{');
        if (in.peek() == '}') in.at++;
        else {
            while (true) {
                String key = in.string();
                in.expect(':');
                values.put(key, in.peek() == '"' ? in.string() : in.bare());
                if (in.peek() == ',') { in.at++; continue; }
                in.expect('}');
                break;
            }
        }
        if (in.peek() != 0) throw new IllegalArgumentException("Unexpected text after JSON object");
        return values;
    }

    private char peek() {
        while (at < text.length() && Character.isWhitespace(text.charAt(at))) at++;
        return at < text.length() ? text.charAt(at) : 0;
    }

    private void expect(char c) {
        if (peek() != c) throw new IllegalArgumentException("Invalid JSON: expected " + c);
        at++;
    }

    private String string() {
        expect('"');
        StringBuilder out = new StringBuilder();
        while (at < text.length()) {
            char c = text.charAt(at++);
            if (c == '"') return out.toString();
            if (c != '\\') { out.append(c); continue; }
            if (at >= text.length()) break;
            char e = text.charAt(at++);
            if (e == 'u') {
                if (at + 4 > text.length()) break;
                out.append((char) Integer.parseInt(text.substring(at, at + 4), 16));
                at += 4;
            } else out.append(e == 'n' ? '\n' : e == 't' ? '\t' : e == 'r' ? '\r' : e == 'b' ? '\b' : e == 'f' ? '\f' : e);
        }
        throw new IllegalArgumentException("Invalid JSON string");
    }

    private String bare() {
        int start = at;
        while (at < text.length() && ",}".indexOf(text.charAt(at)) < 0) at++;
        String value = text.substring(start, at).trim();
        if (value.equals("true") || value.equals("false") || value.matches("-?\\d+(\\.\\d+)?")) return value;
        throw new IllegalArgumentException("Invalid JSON value");
    }
}
