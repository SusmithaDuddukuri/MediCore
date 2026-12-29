package com.medicore.web;

import java.util.Map;

/** One incoming HTTP request with its decoded parameters. */
public record Request(String method, String path, Map<String, String> query, Map<String, String> form,
                      Map<String, String> pathParams, Session session, String body) {
    public String query(String key) { return query.getOrDefault(key, ""); }
    public String form(String key) { return form.getOrDefault(key, "").trim(); }

    public long id() {
        try { return Long.parseLong(pathParams.getOrDefault("id", "")); }
        catch (NumberFormatException e) { throw new NotFoundException(); }
    }

    public int page() {
        try { return Math.max(1, Integer.parseInt(query("page"))); }
        catch (NumberFormatException e) { return 1; }
    }

    public Request withPathParams(Map<String, String> params) {
        return new Request(method, path, query, form, params, session, body);
    }
}
