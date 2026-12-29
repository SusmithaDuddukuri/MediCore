package com.medicore.web;

import com.medicore.core.Access;
import com.medicore.core.User;
import com.medicore.core.Users;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/** HTTP front door: static files, login, sessions, CSRF checks, then the router. */
public final class Server {
    static {
        System.setProperty("sun.net.httpserver.nodelay", "true");
    }

    private static final int MAX_BODY = 1_000_000;
    private static final long IDLE_LIMIT_MS = 60L * 60 * 1000;

    private final Router router;
    private final Users users;
    private final Path staticDir;
    private final Consumer<Session> decorator;
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final Map<String, Session> apiLogins = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();
    private HttpServer http;

    public Server(Router router, Users users, Path staticDir, Consumer<Session> decorator) {
        this.decorator = decorator;
        this.router = router;
        this.users = users;
        this.staticDir = staticDir;
    }

    public int start(String host, int port) throws IOException {
        http = HttpServer.create(new InetSocketAddress(host, port), 0);
        http.createContext("/", this::serve);
        http.setExecutor(Executors.newCachedThreadPool());
        http.start();
        return http.getAddress().getPort();
    }

    public void stop() { http.stop(0); }

    private void serve(HttpExchange exchange) throws IOException {
        try (exchange) {
            Response response;
            try {
                response = respond(exchange);
            } catch (NotFoundException e) {
                response = error(404, "Page not found");
            } catch (RuntimeException e) {
                e.printStackTrace();
                response = error(500, "Something went wrong");
            }
            send(exchange, response);
        }
    }

    private static Response error(int status, String message) {
        return Response.html(status, "<!DOCTYPE html><html><head><link rel=\"stylesheet\" href=\"/static/app.css\">"
                + "</head><body><main><h1>" + message + "</h1><a class=\"button\" href=\"/\">Back to dashboard</a>"
                + "</main></body></html>");
    }

    private Response respond(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/static/app.css")) return file("app.css", "text/css");
        if (path.equals("/static/app.js")) return file("app.js", "text/javascript");

        byte[] body = exchange.getRequestBody().readNBytes(MAX_BODY + 1);
        if (body.length > MAX_BODY) return error(413, "Request too large");
        Map<String, String> query = parse(exchange.getRequestURI().getRawQuery());
        String text = new String(body, StandardCharsets.UTF_8);
        if (path.startsWith("/api/")) return api(exchange, method, path, query, text);
        Map<String, String> form = parse(text);
        Session session = currentSession(exchange);
        Request request = new Request(method, path, query, form, Map.of(), session, text);

        if (path.equals("/login")) return login(exchange, request);
        if (session == null) return Response.redirect("/login");
        if (method.equals("POST") && !session.csrf().equals(form.get("_csrf")))
            return error(403, "Your form expired. Go back and reload the page");
        if (path.equals("/logout") && method.equals("POST")) {
            sessions.remove(session.id());
            exchange.getResponseHeaders().add("Set-Cookie", "sid=; Path=/; Max-Age=0");
            return Response.redirect("/login");
        }
        if (!Access.allowed(session, method, path)) return error(403, "You do not have access to this page");
        // Sets the theme and notification count used by the page layout.
        decorator.accept(session);
        return router.dispatch(request);
    }

    /** Re-reads the account on every request. */
    private boolean current(Session session) {
        User latest = users.find(session.user().id()).orElse(null);
        if (latest == null || !session.stillValid(latest)) return false;
        session.refresh(latest);
        return true;
    }

    /** REST calls use HTTP Basic sign-in and never rely on the browser cookie. */
    private Response api(HttpExchange exchange, String method, String path, Map<String, String> query, String body) {
        Session session = basicSession(exchange.getRequestHeaders().getFirst("Authorization"));
        if (session == null) return Response.json(401, "{\"error\":\"Sign in with HTTP Basic authentication\"}");
        if (!Access.allowed(session, method, path))
            return Response.json(403, "{\"error\":\"Your role does not allow this\"}");
        try {
            return router.dispatch(new Request(method, path, query, Map.of(), Map.of(), session, body));
        } catch (NotFoundException e) {
            return Response.json(404, "{\"error\":\"Not found\"}");
        } catch (IllegalArgumentException e) {
            return Response.json(400, Json.object(Map.of("error", String.valueOf(e.getMessage()))));
        }
    }

    private Session basicSession(String header) {
        if (header == null || !header.startsWith("Basic ")) return null;
        Session known = apiLogins.get(header);
        if (known != null && current(known)) return known;
        try {
            String[] pair = new String(Base64.getDecoder().decode(header.substring(6).trim()),
                    StandardCharsets.UTF_8).split(":", 2);
            if (pair.length != 2) return null;
            var user = users.verify(pair[0], pair[1]);
            if (user.isEmpty()) return null;
            Session s = new Session(token(), user.get(), token());
            apiLogins.put(header, s);
            return s;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private Response login(HttpExchange exchange, Request request) {
        String message = "";
        if (request.method().equals("POST")) {
            var user = users.verify(request.form("username"), request.form().getOrDefault("password", ""));
            if (user.isPresent()) {
                Session s = new Session(token(), user.get(), token());
                sessions.put(s.id(), s);
                exchange.getResponseHeaders().add("Set-Cookie", "sid=" + s.id() + "; Path=/; HttpOnly; SameSite=Strict");
                return Response.redirect("/");
            }
            message = "<p class=\"error\">Wrong username or password</p>";
        }
        return Response.html(Html.page(new Request("GET", "/login", Map.of(), Map.of(), Map.of(), null, ""), "Sign in",
                "<section class=\"card login\"><h1>MediCore</h1><p class=\"hint\">Hospital management sign in</p>" + message
                + "<form method=\"post\" action=\"/login\">"
                + Html.field("username", "Username", "text", request.form("username"), null, true)
                + Html.field("password", "Password", "password", "", null, true)
                + "<button>Sign in</button></form>"
                + "<p class=\"hint\">Demo users: admin / admin123, reception / reception123, doctor / doctor123, nurse / nurse123</p></section>"));
    }

    private Session currentSession(HttpExchange exchange) {
        String cookies = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookies == null) return null;
        for (String cookie : cookies.split(";")) {
            String[] pair = cookie.trim().split("=", 2);
            if (pair.length == 2 && pair[0].equals("sid")) {
                Session s = sessions.get(pair[1]);
                if (s == null) continue;
                if (System.currentTimeMillis() - s.lastSeen() > IDLE_LIMIT_MS || !current(s)) {
                    sessions.remove(s.id());
                    return null;
                }
                s.touch();
                return s;
            }
        }
        return null;
    }

    private String token() {
        byte[] bytes = new byte[24];
        random.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    private static Map<String, String> parse(String encoded) {
        Map<String, String> values = new LinkedHashMap<>();
        if (encoded == null || encoded.isEmpty()) return values;
        for (String pair : encoded.split("&")) {
            String[] kv = pair.split("=", 2);
            try {
                values.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                        kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "");
            } catch (IllegalArgumentException ignored) {
                // A badly encoded pair is dropped; validation reports the missing field.
            }
        }
        return values;
    }

    private Response file(String name, String type) throws IOException {
        return new Response(200, type + "; charset=utf-8", Files.readAllBytes(staticDir.resolve(name)), null, null);
    }

    private void send(HttpExchange exchange, Response response) throws IOException {
        var headers = exchange.getResponseHeaders();
        headers.set("Content-Type", response.contentType());
        headers.set("X-Content-Type-Options", "nosniff");
        headers.set("X-Frame-Options", "DENY");
        headers.set("Content-Security-Policy", "default-src 'self'");
        if (response.location() != null) headers.set("Location", response.location());
        if (response.fileName() != null)
            headers.set("Content-Disposition", "attachment; filename=\"" + response.fileName() + "\"");
        byte[] body = response.body();
        exchange.sendResponseHeaders(response.status(), body.length == 0 ? -1 : body.length);
        if (body.length > 0) try (OutputStream out = exchange.getResponseBody()) { out.write(body); }
    }
}
