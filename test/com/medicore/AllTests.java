package com.medicore;

import com.medicore.modules.AllModuleTests;
import com.medicore.web.Server;

import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Service tests for every module, then a real-HTTP walk over every link and form. */
public final class AllTests {
    private static final Pattern HREF = Pattern.compile("(?:href|src)=\"(/[^\"]*)\"");
    private static final Pattern FORM = Pattern.compile("<form[^>]*action=\"([^\"]+)\"[^>]*>(.*?)</form>", Pattern.DOTALL);
    private static final Pattern CONTROL = Pattern.compile("<(input|select|textarea)[^>]*?name=\"([^\"]+)\"[^>]*>");

    private final HttpClient client = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();
    private final String root;
    private String csrf = "";

    private AllTests(int port) { root = "http://127.0.0.1:" + port; }

    public static void main(String[] args) throws Exception {
        Path temp = Files.createTempDirectory("medicore-test");
        AllModuleTests.run(temp.resolve("services"));
        System.out.println("Service tests passed: " + Check.passed + " checks");

        Server server = App.create(temp.resolve("web"), Path.of("static"));
        int port = server.start("127.0.0.1", 0);
        try {
            AllTests web = new AllTests(port);
            web.security();
            web.signIn("admin", "admin123");
            web.crawl();
            web.coreWorkflows();
            web.everyForm();
            web.signOut();
            for (String[] role : new String[][]{{"reception", "reception123"}, {"doctor", "doctor123"}, {"nurse", "nurse123"}}) {
                AllTests as = new AllTests(port);
                as.signIn(role[0], role[1]);
                as.crawl();
                as.permissions(role[0]);
            }
            new AllTests(port).accounts();
        } finally {
            server.stop();
            try (Stream<Path> files = Files.walk(temp)) {
                files.sorted(Comparator.reverseOrder()).forEach(f -> f.toFile().delete());
            }
        }
        System.out.println("ALL TESTS PASSED: " + Check.passed + " checks");
    }

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        return client.send(HttpRequest.newBuilder(URI.create(root + path)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, Map<String, String> form) throws IOException, InterruptedException {
        Map<String, String> all = new LinkedHashMap<>(form);
        all.putIfAbsent("_csrf", csrf);
        String body = all.entrySet().stream()
                .map(e -> enc(e.getKey()) + "=" + enc(e.getValue())).collect(Collectors.joining("&"));
        return client.send(HttpRequest.newBuilder(URI.create(root + path))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }

    private static String enc(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }
    private static String location(HttpResponse<?> r) { return r.headers().firstValue("Location").orElse(""); }

    private void expect(String path, int status) throws Exception {
        int actual = get(path).statusCode();
        Check.that(actual == status, path + " expected " + status + " got " + actual);
    }

    private int api(String method, String path, String user, String password) throws Exception {
        String auth = "Basic " + java.util.Base64.getEncoder()
                .encodeToString((user + ":" + password).getBytes(StandardCharsets.UTF_8));
        return call(method, "/api" + path, method.equals("GET") || method.equals("DELETE") ? null : "{}", auth).statusCode();
    }

    private void permissions(String user) throws Exception {
        String cardio = "/departments/cardiology/";
        String other = "/departments/neurology/vitals";
        expect("/users", 403);
        expect("/users/new", 403);
        expect("/users/1/edit", 403);
        expect("/profile", 200);
        portal(user);
        expect("/doctors", user.equals("reception") ? 200 : 403);
        expect("/patients/1", 200);
        expect("/patients/2", user.equals("doctor") ? 404 : 200);
        expect("/appointments/2", user.equals("reception") ? 200 : 404);
        Check.that(post("/patients/1/delete", Map.of()).statusCode() == 403, user + " cannot delete patients");
        Check.that(post("/users/new", Map.of()).statusCode() == 403, user + " cannot create users");
        Check.that(api("DELETE", cardio + "vitals/1", user, user + "123") == 403, user + " cannot delete by API");
        boolean desk = user.equals("reception"), doctor = user.equals("doctor");
        expect("/bills", desk ? 200 : 403);
        expect("/bills/new", desk ? 200 : 403);
        expect("/bills/export.csv", desk ? 200 : 403);
        expect("/bills/1/edit", 403);
        expect("/patients/new", desk ? 200 : 403);
        expect("/patients/1/edit/", desk ? 200 : 403);
        expect("/appointments/new", desk ? 200 : 403);
        expect("/doctors/new", 403);
        expect(cardio + "purchases", 403);
        expect(cardio + "prescriptions", desk ? 403 : 200);
        expect(cardio + "prescriptions/new", doctor ? 200 : 403);
        expect(cardio + "prescriptions/import", doctor ? 200 : 403);
        expect(cardio + "vitals/new", user.equals("nurse") ? 200 : 403);
        expect(cardio + "feedback", desk ? 200 : 403);
        expect(other, 403);
        expect("/departments/neurology", desk ? 200 : 403);
        Check.that(api("GET", cardio + "prescriptions", user, user + "123") == (desk ? 403 : 200), user + " API read");
        Check.that(api("POST", cardio + "prescriptions", user, user + "123") == (doctor ? 422 : 403), user + " API write");
        Check.that(api("GET", other, user, user + "123") == 403, user + " API other department");
        if (doctor) {
            expect("/appointments/1", 200);
            Check.that(!get("/appointments/export.csv").body().contains("Kiran"), "doctor export has own rows only");
            Check.that(post("/appointments/2/complete", Map.of()).statusCode() == 404, "cannot complete another's visit");
            Check.that(location(post("/appointments/1/complete", Map.of())).equals("/appointments/1"), "complete own visit");
            Check.that(get("/appointments/1").body().contains("<dd>Completed</dd>"), "visit completed");
        }
    }

    /** Own dashboard, notifications, settings and About for one role. */
    private void portal(String user) throws Exception {
        String own = user.equals("reception") ? "Front desk" : user.equals("doctor") ? "My clinic" : "Ward station";
        String home = get("/").body();
        Check.that(home.contains("<h1>" + own + "</h1>"), user + " has its own dashboard");
        Check.that(!home.contains("Hospital control centre"), user + " does not see the admin dashboard");
        expect("/about", 200);
        expect("/notifications", 200);
        Check.that(home.contains("class=\"badge\""), user + " sees a notification count");
        Check.that(location(post("/notifications/read", Map.of())).equals("/notifications"), user + " marks all read");
        Check.that(!get("/").body().contains("class=\"badge\""), user + " badge cleared");
        Check.that(post("/settings", Map.of("theme", "Neon")).statusCode() == 422, user + " bad setting refused");
        Check.that(location(post("/settings", Map.of("theme", "Dark", "accent", "Purple", "density", "Compact",
                "badge", "Show"))).equals("/settings"), user + " settings saved");
        Check.that(get("/").body().contains("theme-dark accent-purple density-compact"), user + " settings applied");
    }

    /** Profile, password change, user creation and disabling. */
    private void accounts() throws Exception {
        signIn("admin", "admin123");
        Check.that(post("/users/new", Map.of("username", "x")).statusCode() == 422, "bad user refused");
        var form = new LinkedHashMap<String, String>(Map.of("username", "nurse2", "fullName", "Second Nurse",
                "password", "Secret123", "role", "NURSE", "department", "Neurology", "active", "Yes"));
        Check.that(location(post("/users/new", form)).equals("/users"), "user created");
        Check.that(post("/users/new", form).body().contains("already exists"), "duplicate refused");
        Check.that(post("/users/1/edit", Map.of("fullName", "A", "role", "NURSE", "department", "Neurology",
                "active", "Yes")).statusCode() == 422, "admin cannot demote self");
        Matcher id = Pattern.compile("nurse2</td>.*?/users/(\\d+)/edit").matcher(get("/users").body());
        Check.that(id.find(), "new user listed");

        AllTests nurse = new AllTests(Integer.parseInt(root.substring(root.lastIndexOf(':') + 1)));
        nurse.signIn("nurse2", "Secret123");
        nurse.expect("/departments/neurology/vitals", 200);
        nurse.expect("/departments/cardiology/vitals", 403);
        Check.that(location(nurse.post("/profile", Map.of("fullName", "Renamed Nurse", "phone", "9876543210",
                "email", "n@example.com"))).equals("/profile"), "profile saved");
        Check.that(nurse.get("/profile").body().contains("Renamed Nurse"), "profile shown");
        Check.that(nurse.post("/profile/password", Map.of("current", "wrong", "password", "Another123",
                "confirm", "Another123")).statusCode() == 422, "wrong current password");
        Check.that(location(nurse.post("/profile/password", Map.of("current", "Secret123", "password", "Another123",
                "confirm", "Another123"))).equals("/profile"), "password changed");
        nurse.expect("/profile", 200);
        Check.that(api("GET", "/departments/neurology/vitals", "nurse2", "Secret123") == 401, "old password rejected");
        Check.that(api("GET", "/departments/neurology/vitals", "nurse2", "Another123") == 200, "new password works");

        Check.that(location(post("/users/" + id.group(1) + "/edit", Map.of("fullName", "Renamed Nurse", "role", "NURSE",
                "department", "Neurology", "active", "No"))).equals("/users"), "user disabled");
        Check.that(location(nurse.get("/profile")).equals("/login"), "disabled user is signed out");
        Check.that(api("GET", "/departments/neurology/vitals", "nurse2", "Another123") == 401, "disabled API login");
    }

    private void security() throws Exception {
        Check.that(location(get("/patients")).equals("/login"), "signed-out visitors go to login");
        Check.that(post("/login", Map.of("username", "admin", "password", "wrong")).body().contains("Wrong username"),
                "bad password rejected");
    }

    private void signIn(String user, String password) throws Exception {
        Check.that(location(post("/login", Map.of("username", user, "password", password))).equals("/"), "login " + user);
        Matcher m = Pattern.compile("name=\"_csrf\" value=\"([0-9a-f]+)\"").matcher(get("/").body());
        Check.that(m.find(), "CSRF token present");
        csrf = m.group(1);
    }

    private void signOut() throws Exception {
        Check.that(location(post("/logout", Map.of())).equals("/login"), "logout redirects");
        Check.that(location(get("/")).equals("/login"), "session ended");
        signIn("reception", "reception123");
        Check.that(post("/patients/1/delete", Map.of()).statusCode() == 403, "staff cannot delete");
        Check.that(post("/patients/new", Map.of("_csrf", "forged")).statusCode() == 403, "forged form rejected");
    }

    /** Follows every internal link reachable from the dashboard. */
    private void crawl() throws Exception {
        var queue = new ArrayDeque<String>();
        Set<String> seen = new HashSet<>();
        queue.add("/");
        seen.add("/");
        while (!queue.isEmpty()) {
            String path = queue.poll();
            HttpResponse<String> response = get(path);
            Check.that(response.statusCode() == 200, "GET " + path + " returned " + response.statusCode());
            if (!response.headers().firstValue("Content-Type").orElse("").startsWith("text/html")) continue;
            Matcher m = HREF.matcher(response.body());
            while (m.find()) {
                String link = m.group(1).replace("&amp;", "&");
                if (seen.add(link)) queue.add(link);
            }
        }
        Check.that(get("/nope").statusCode() == 404, "unknown page gives 404");
        Check.that(get("/patients/999999").statusCode() == 404, "unknown record gives 404");
        System.out.println("Crawled " + seen.size() + " links, all OK");
    }

    private void coreWorkflows() throws Exception {
        var patient = new LinkedHashMap<String, String>(Map.of("name", "<b>Test</b>", "gender", "Other",
                "birthDate", "2000-01-01", "phone", "9999999999", "address", "Line one\nLine\ttwo"));
        String created = location(post("/patients/new", patient));
        Check.that(created.startsWith("/patients/"), "patient created");
        Check.that(!get(created).body().contains("<b>Test</b>"), "HTML is escaped");
        String id = created.substring(created.lastIndexOf('/') + 1);

        Map<String, String> visit = Map.of("patientId", id, "doctorId", "1", "date", "2027-03-01", "time", "11:30",
                "reason", "Review", "status", "Booked");
        post("/appointments/new", Map.of("patientId", "1", "doctorId", "2", "date", "2027-04-01", "time", "09:00",
                "reason", "Other doctor", "status", "Booked"));
        String booked = location(post("/appointments/new", visit));
        Check.that(booked.startsWith("/appointments/"), "appointment booked");
        Check.that(post("/appointments/new", visit).body().contains("already booked"), "double booking blocked");

        String bill = location(post("/bills/new", Map.of("patientId", id, "date", "2026-12-01", "description", "Scan",
                "amount", "1000", "taxPercent", "18", "status", "Unpaid")));
        Check.that(get(bill).body().contains("1180.00"), "bill total includes tax");
        Check.that(location(post(bill + "/pay", Map.of())).equals(bill), "pay button");
        Check.that(get(bill).body().contains("<dd>Paid</dd>"), "bill marked paid");

        post(created + "/delete", Map.of());
        Check.that(get(created).statusCode() == 200, "patient with history is kept");
        post(booked + "/delete", Map.of());
        post(bill + "/delete", Map.of());
        Check.that(location(post(created + "/delete", Map.of())).equals("/patients"), "patient deleted");
        Check.that(get(created).statusCode() == 404, "deleted patient is gone");
    }

    /** Fills each "new" form from its own HTML, then edits and deletes the record. */
    private void everyForm() throws Exception {
        String index = get("/departments").body();
        int modules = 0;
        Matcher departments = Pattern.compile("href=\"(/departments/[^\"]+)\"").matcher(index);
        while (departments.find()) {
            Matcher registers = Pattern.compile("data-name=\"[^\"]+\" href=\"([^\"]+)\"").matcher(get(departments.group(1)).body());
            while (registers.find()) {
                String base = registers.group(1);
                Map<String, String> values = fill(get(base + "/new").body(), base + "/new");
                Check.that(post(base + "/new", Map.of()).statusCode() == 422, base + " empty form shows errors");
                String record = location(post(base + "/new", values));
                Check.that(record.startsWith(base + "/"), base + " create");
                Check.that(get(record).statusCode() == 200, base + " view");
                Check.that(get(record + "/edit").statusCode() == 200, base + " edit form");
                Check.that(location(post(record + "/edit", values)).equals(record), base + " save edit");
                Check.that(get(base + "?q=&sort=&dir=desc&page=1").body().contains(record), base + " listed");
                Check.that(get(base + "/export.csv").body().lines().count() >= 2, base + " export");
                Check.that(location(post(record + "/delete", Map.of())).equals(base), base + " delete");
                Check.that(get(base + "/report").statusCode() == 200, base + " report");
                extras(base, values);
                modules++;
            }
        }
        Check.that(modules == 648, "all modules exercised, got " + modules);
        System.out.println("Exercised create, view, edit, export and delete in " + modules + " modules");
    }

    /** CSV import form, filters, print view and the REST API of one module. */
    private void extras(String base, Map<String, String> values) throws Exception {
        String page = get(base + "/import").body();
        Matcher header = Pattern.compile("<textarea[^>]*>([^<]*)</textarea>").matcher(page);
        Check.that(header.find(), base + " import form");
        StringBuilder row = new StringBuilder();
        for (String name : header.group(1).strip().split(",")) row.append(row.length() > 0 ? "," : "").append(values.get(name));
        Check.that(post(base + "/import", Map.of("csv", "bad")).statusCode() == 422, base + " bad import");
        Check.that(location(post(base + "/import", Map.of("csv", header.group(1) + row))).equals(base), base + " import");

        String api = "/api" + base;
        String json = com.medicore.web.Json.object(values);
        Check.that(call("GET", api, null, null).statusCode() == 401, api + " needs sign-in");
        HttpResponse<String> made = call("POST", api, json, ADMIN);
        Check.that(made.statusCode() == 201, api + " create " + made.body());
        Matcher id = Pattern.compile("\"id\":(\\d+)").matcher(made.body());
        Check.that(id.find(), api + " id returned");
        String one = api + "/" + id.group(1);
        Check.that(call("GET", one, null, ADMIN).statusCode() == 200, api + " read");
        Check.that(call("PUT", one, json, ADMIN).statusCode() == 200, api + " update");
        Check.that(call("POST", api, "{}", ADMIN).statusCode() == 422, api + " validation");
        Check.that(call("POST", api, "not json", ADMIN).statusCode() == 400, api + " bad JSON");
        Check.that(call("GET", api, null, ADMIN).body().contains("\"total\":2"), api + " list");
        Check.that(get(base + "/" + id.group(1) + "/print").statusCode() == 200, base + " print");
        Check.that(call("DELETE", one, null, ADMIN).statusCode() == 200, api + " delete");
        Check.that(call("GET", one, null, ADMIN).statusCode() == 404, api + " gone");
    }

    private HttpResponse<String> call(String method, String path, String body, String auth) throws Exception {
        var request = HttpRequest.newBuilder(URI.create(root + path)).method(method,
                body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body));
        if (auth != null) request.header("Authorization", auth);
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static final String ADMIN = "Basic "
            + java.util.Base64.getEncoder().encodeToString("admin:admin123".getBytes(StandardCharsets.UTF_8));

    private static Map<String, String> fill(String html, String action) {
        Matcher forms = FORM.matcher(html);
        while (forms.find()) {
            if (!forms.group(1).equals(action)) continue;
            Map<String, String> values = new LinkedHashMap<>();
            Matcher control = CONTROL.matcher(forms.group(2));
            while (control.find()) {
                String tag = control.group(1), name = control.group(2), whole = control.group();
                if (name.equals("_csrf")) continue;
                String value = "Sample text";
                if (tag.equals("select")) {
                    Matcher option = Pattern.compile("<option value=\"([^\"]+)\"")
                            .matcher(forms.group(2).substring(control.end()));
                    Check.that(option.find(), "select has options");
                    value = option.group(1);
                } else if (whole.contains("type=\"date\"")) value = "2026-05-20";
                else if (whole.contains("type=\"number\"")) value = "3";
                else if (whole.contains("type=\"tel\"")) value = "9876543210";
                else if (whole.contains("type=\"email\"")) value = "a@example.com";
                values.put(name, value);
            }
            return values;
        }
        throw new AssertionError("No form posting to " + action);
    }
}
