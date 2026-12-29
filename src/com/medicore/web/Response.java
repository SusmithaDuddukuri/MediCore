package com.medicore.web;

import java.nio.charset.StandardCharsets;

/** What a handler sends back. */
public record Response(int status, String contentType, byte[] body, String location, String fileName) {
    public static Response html(String html) { return html(200, html); }
    public static Response html(int status, String html) {
        return new Response(status, "text/html; charset=utf-8", html.getBytes(StandardCharsets.UTF_8), null, null);
    }
    public static Response json(int status, String json) {
        return new Response(status, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8), null, null);
    }
    public static Response redirect(String location) {
        return new Response(303, "text/plain", new byte[0], location, null);
    }
    public static Response csv(String fileName, String csv) {
        return new Response(200, "text/csv; charset=utf-8", csv.getBytes(StandardCharsets.UTF_8), null, fileName);
    }
}
