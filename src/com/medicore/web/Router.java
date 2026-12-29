package com.medicore.web;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Matches "METHOD /path/{id}" routes. Exact routes are looked up directly. */
public final class Router {
    private record Pattern(String method, String[] parts, Handler handler) { }

    private final Map<String, Handler> exact = new HashMap<>();
    private final List<Pattern> patterns = new ArrayList<>();

    public void get(String path, Handler handler) { add("GET", path, handler); }
    public void post(String path, Handler handler) { add("POST", path, handler); }
    public void put(String path, Handler handler) { add("PUT", path, handler); }
    public void delete(String path, Handler handler) { add("DELETE", path, handler); }

    private void add(String method, String path, Handler handler) {
        if (path.contains("{")) patterns.add(new Pattern(method, path.split("/"), handler));
        else if (exact.put(method + " " + path, handler) != null)
            throw new IllegalStateException("Duplicate route " + method + " " + path);
    }

    public Response dispatch(Request request) {
        Handler direct = exact.get(request.method() + " " + request.path());
        if (direct != null) return direct.handle(request);
        String[] actual = request.path().split("/");
        for (Pattern p : patterns) {
            if (!p.method().equals(request.method()) || p.parts().length != actual.length) continue;
            Map<String, String> params = new HashMap<>();
            boolean matched = true;
            for (int i = 0; i < actual.length && matched; i++) {
                String part = p.parts()[i];
                if (part.startsWith("{")) params.put(part.substring(1, part.length() - 1), actual[i]);
                else matched = part.equals(actual[i]);
            }
            if (matched) return p.handler().handle(request.withPathParams(params));
        }
        throw new NotFoundException();
    }
}
