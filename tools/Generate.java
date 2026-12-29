import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/** Writes the department register modules. Run from the project folder: java tools/Generate.java */
public class Generate {
    record Field(String name, String label, String type, List<String> options) { }
    record Kind(String slug, String type, String title, List<Field> fields) { }

    static final String[] DEPARTMENTS = {
        "Cardiology", "Neurology", "Orthopedics", "Pediatrics", "Oncology", "Radiology", "Pathology", "Dermatology",
        "Psychiatry", "Nephrology", "Urology", "Gastroenterology", "Pulmonology", "Endocrinology", "Rheumatology",
        "Ophthalmology", "Otolaryngology", "Gynecology", "Obstetrics", "Anesthesiology", "Emergency", "Intensive Care",
        "General Surgery", "Plastic Surgery", "Neurosurgery", "Hematology", "Geriatrics", "Physiotherapy",
        "Dentistry", "Neonatology", "Infectious Disease", "Immunology", "Vascular Surgery",
        "Thoracic Surgery", "Palliative Care", "Sports Medicine"};

    // slug, class name, title, fields as name:Label:type[:choices]
    static final String[][] KINDS = {
        {"admissions", "Admission", "Admissions", "patientName:Patient name:text", "admittedOn:Admitted on:date", "ward:Ward:text", "bedNumber:Bed number:int", "priority:Priority:choice:Routine|Urgent|Critical", "contactPhone:Contact phone:phone", "reason:Reason:area", "deposit:Deposit:money"},
        {"lab-orders", "LabOrder", "Lab orders", "patientName:Patient name:text", "testName:Test name:text", "orderedOn:Ordered on:date", "orderedBy:Ordered by:text", "sample:Sample:choice:Blood|Urine|Tissue|Swab", "price:Price:money", "turnaroundHours:Turnaround hours:int", "notes:Notes:area"},
        {"prescriptions", "Prescription", "Prescriptions", "patientName:Patient name:text", "medicine:Medicine:text", "dosage:Dosage:text", "timesPerDay:Times per day:int", "days:Days:int", "startDate:Start date:date", "prescriber:Prescriber:text", "instructions:Instructions:area"},
        {"procedures", "Procedure", "Procedures", "patientName:Patient name:text", "procedureName:Procedure name:text", "scheduledOn:Scheduled on:date", "surgeon:Surgeon:text", "theatre:Theatre number:int", "estimate:Estimate:money", "consent:Consent:choice:Pending|Signed|Refused", "notes:Notes:area"},
        {"referrals", "Referral", "Referrals", "patientName:Patient name:text", "referredTo:Referred to:text", "referredOn:Referred on:date", "urgency:Urgency:choice:Routine|Soon|Immediate", "referrer:Referrer:text", "replyEmail:Reply email:email", "contactPhone:Contact phone:phone", "summary:Summary:area"},
        {"staff-roster", "Shift", "Staff roster", "staffName:Staff name:text", "role:Role:choice:Doctor|Nurse|Technician|Attendant", "shiftDate:Shift date:date", "shift:Shift:choice:Morning|Evening|Night", "hours:Hours:int", "phone:Phone:phone", "email:Email:email", "remarks:Remarks:area"},
        {"equipment", "Equipment", "Equipment", "itemName:Item name:text", "serialNumber:Serial number:text", "purchasedOn:Purchased on:date", "cost:Cost:money", "condition:Condition:choice:Good|Fair|Needs repair", "location:Location:text", "warrantyMonths:Warranty months:int", "notes:Notes:area"},
        {"maintenance", "Maintenance", "Maintenance requests", "itemName:Item name:text", "reportedOn:Reported on:date", "reportedBy:Reported by:text", "severity:Severity:choice:Low|Medium|High", "technician:Technician:text", "estimate:Estimate:money", "downtimeHours:Downtime hours:int", "problem:Problem:area"},
        {"inventory", "Stock", "Inventory", "itemName:Item name:text", "batch:Batch:text", "quantity:Quantity:int", "reorderLevel:Reorder level:int", "unitPrice:Unit price:money", "expiresOn:Expires on:date", "supplier:Supplier:text", "notes:Notes:area"},
        {"incidents", "Incident", "Incident reports", "title:Title:text", "occurredOn:Occurred on:date", "place:Place:text", "severity:Severity:choice:Minor|Moderate|Major", "reportedBy:Reported by:text", "contactPhone:Contact phone:phone", "peopleInvolved:People involved:int", "description:Description:area"},
        {"discharges", "Discharge", "Discharges", "patientName:Patient name:text", "dischargedOn:Discharged on:date", "doctor:Doctor:text", "outcome:Outcome:choice:Recovered|Improved|Transferred", "followUpDays:Follow-up in days:int", "finalAmount:Final amount:money", "contactPhone:Contact phone:phone", "summary:Summary:area"},
        {"follow-ups", "FollowUp", "Follow-ups", "patientName:Patient name:text", "dueOn:Due on:date", "doctor:Doctor:text", "mode:Mode:choice:Visit|Phone|Video", "phone:Phone:phone", "email:Email:email", "attempts:Contact attempts:int", "notes:Notes:area"},
        {"vitals", "VitalSign", "Vital signs", "patientName:Patient name:text", "recordedOn:Recorded on:date", "pulse:Pulse:int", "systolic:Systolic pressure:int", "diastolic:Diastolic pressure:int", "oxygen:Oxygen percent:int", "recordedBy:Recorded by:text", "notes:Notes:area"},
        {"diet-plans", "DietPlan", "Diet plans", "patientName:Patient name:text", "startDate:Start date:date", "dietType:Diet type:choice:Normal|Soft|Liquid|Diabetic", "mealsPerDay:Meals per day:int", "dietitian:Dietitian:text", "costPerDay:Cost per day:money", "days:Days:int", "instructions:Instructions:area"},
        {"trainings", "Training", "Staff trainings", "topic:Topic:text", "trainer:Trainer:text", "heldOn:Held on:date", "seats:Seats:int", "mode:Mode:choice:Classroom|Online|Workshop", "budget:Budget:money", "contactEmail:Contact email:email", "agenda:Agenda:area"},
        {"feedback", "Feedback", "Patient feedback", "patientName:Patient name:text", "receivedOn:Received on:date", "rating:Rating 1 to 5:int", "channel:Channel:choice:Desk|Phone|Online", "phone:Phone:phone", "email:Email:email", "assignedTo:Assigned to:text", "comments:Comments:area"},
        {"purchases", "PurchaseOrder", "Purchase orders", "itemName:Item name:text", "supplier:Supplier:text", "orderedOn:Ordered on:date", "quantity:Quantity:int", "unitPrice:Unit price:money", "approval:Approval:choice:Requested|Approved|Rejected", "requestedBy:Requested by:text", "justification:Justification:area"},
        {"insurance-claims", "Claim", "Insurance claims", "patientName:Patient name:text", "insurer:Insurer:text", "policyNumber:Policy number:text", "filedOn:Filed on:date", "claimed:Claimed amount:money", "approved:Approved amount:money", "stage:Stage:choice:Filed|Review|Settled|Rejected", "remarks:Remarks:area"},
    };

    static final Path SRC = Path.of("src/com/medicore/modules");
    static final Path TEST = Path.of("test/com/medicore/modules");

    public static void main(String[] args) throws IOException {
        List<Kind> kinds = Arrays.stream(KINDS).map(Generate::parse).toList();
        List<String> departments = new ArrayList<>();
        for (String department : DEPARTMENTS) departments.add(department(department, kinds));
        write(SRC.resolve("Registry.java"), registry(departments));
        write(TEST.resolve("AllModuleTests.java"), allTests(departments));
        System.out.println("Generated " + DEPARTMENTS.length * kinds.size() + " modules");
    }

    static Kind parse(String[] row) {
        List<Field> fields = new ArrayList<>();
        for (int i = 3; i < row.length; i++) {
            String[] p = row[i].split(":");
            fields.add(new Field(p[0], p[1], p[2], p.length > 3 ? List.of(p[3].split("\\|")) : List.of()));
        }
        return new Kind(row[0], row[1], row[2], fields);
    }

    static void write(Path file, String content) throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, content);
    }

    static String cap(String s) { return Character.toUpperCase(s.charAt(0)) + s.substring(1); }

    static String sample(Field f, int n) {
        return switch (f.type) {
            case "date" -> "2026-0" + (n % 8 + 1) + "-15";
            case "int" -> String.valueOf(f.name.equals("rating") ? 4 : 2 + n);
            case "money" -> (100 + n) + ".50";
            case "choice" -> f.options.get(n % f.options.size());
            case "phone" -> "900000000" + (n % 10);
            case "email" -> "user" + n + "@example.com";
            default -> f.label + " " + n;
        };
    }

    static String check(Field f) {
        String k = "\"" + f.name + "\"";
        String args = "errors, " + k + ", value(form, " + k + ")";
        return switch (f.type) {
            case "date" -> "Validate.date(" + args + ");";
            case "int" -> "Validate.number(" + args + ", " + (f.name.equals("rating") ? "1, 5" : "0, 100000") + ");";
            case "money" -> "Validate.money(" + args + ");";
            case "choice" -> "Validate.choice(" + args + ", " + f.name.toUpperCase() + "_OPTIONS);";
            case "phone" -> "Validate.phone(" + args + ");";
            case "email" -> "Validate.email(" + args + ");";
            case "area" -> "Validate.text(" + args + ", 1000);";
            default -> "Validate.text(" + args + ", 120);";
        };
    }

    static String input(Field f, String prefix) {
        String key = "\"" + f.name + "\"";
        if (f.type.equals("choice"))
            return "html.append(Html.select(" + key + ", \"" + f.label + "\",\n                " + prefix
                    + "Service." + f.name.toUpperCase() + "_OPTIONS,\n                values.getOrDefault(" + key
                    + ", \"\"),\n                errors.get(" + key + ")));";
        String type = switch (f.type) {
            case "date" -> "date";
            case "int", "money" -> "number";
            case "phone" -> "tel";
            case "email" -> "email";
            case "area" -> "textarea";
            default -> "text";
        };
        return "html.append(Html.field(" + key + ",\n                \"" + f.label + "\",\n                \"" + type
                + "\",\n                values.getOrDefault(" + key + ", \"\"),\n                errors.get(" + key
                + "),\n                true));";
    }

    static String lines(List<Field> fields, int indent, java.util.function.Function<Field, String> each, String sep) {
        return fields.stream().map(each).collect(Collectors.joining(sep + "\n" + " ".repeat(indent)));
    }

    static String department(String department, List<Kind> kinds) throws IOException {
        String dept = department.replace(" ", "");
        String slug = department.toLowerCase().replace(' ', '-');
        String pkg = dept.toLowerCase();
        StringBuilder registrations = new StringBuilder();
        StringBuilder cards = new StringBuilder();
        StringBuilder tests = new StringBuilder();
        for (Kind kind : kinds) {
            String p = dept + kind.type;
            String kpkg = kind.type.toLowerCase();
            String full = "com.medicore.modules." + pkg + "." + kpkg;
            String base = "/departments/" + slug + "/" + kind.slug;
            Path dir = SRC.resolve(pkg).resolve(kpkg);
            write(dir.resolve(p + ".java"), recordClass(full, p, kind));
            write(dir.resolve(p + "Service.java"), service(full, p, slug + "-" + kind.slug, kind));
            write(dir.resolve(p + "Views.java"), views(full, p, base, department, slug, kind));
            write(dir.resolve(p + "Controller.java"), controller(full, p, base, kind));
            write(dir.resolve(p + "Api.java"), api(full, p, "/api" + base, kind));
            write(dir.resolve(p + "Report.java"), report(full, p, kind));
            write(dir.resolve(p + "Importer.java"), importer(full, p, kind));
            write(TEST.resolve(pkg).resolve(kpkg).resolve(p + "Test.java"), test(full, p, kind));
            registrations.append("        new ").append(full).append('.').append(p)
                    .append("Controller(dataDir).register(router);\n");
            cards.append("            if (Access.canSee(request.session(), \"").append(base)
                    .append("\")) {\n                html.append(\"<a class=\\\"card tile\\\" data-name=\\\"").append(kind.title)
                    .append("\\\" href=\\\"").append(base).append("\\\">").append(kind.title).append("</a>\");\n            }\n");
            tests.append("        ").append(full).append('.').append(p).append("Test.run(dataDir);\n");
        }
        write(SRC.resolve(pkg).resolve(dept + "Module.java"), """
                package com.medicore.modules.%s;

                import com.medicore.core.Access;
                import com.medicore.web.Html;
                import com.medicore.web.Response;
                import com.medicore.web.Router;

                import java.nio.file.Path;

                /** Routes for the %s department. */
                public final class %sModule {
                    private %sModule() { }

                    public static void register(Router router, Path dataDir) {
                        router.get("/departments/%s", request -> {
                            StringBuilder html = new StringBuilder("<p><a href=\\"/departments\\">All departments</a></p><h1>%s</h1>"
                                    + "<p><input id=\\"filter\\" placeholder=\\"Filter registers\\"></p><div class=\\"grid\\">");
                %s            return Response.html(Html.page(request, "%s", html.append("</div>").toString()));
                        });
                %s    }
                }
                """.formatted(pkg, department, dept, dept, slug, department, cards, department, registrations));
        write(TEST.resolve(pkg).resolve(dept + "Tests.java"), """
                package com.medicore.modules.%s;

                import java.nio.file.Path;

                public final class %sTests {
                    private %sTests() { }

                    public static void run(Path dataDir) {
                %s    }
                }
                """.formatted(pkg, dept, dept, tests));
        return department;
    }

    static String recordClass(String pkg, String p, Kind kind) {
        List<Field> f = kind.fields;
        StringBuilder decode = new StringBuilder();
        for (int i = 0; i < f.size(); i++) decode.append(",\n                cells[").append(i + 1).append(']');
        return """
                package %s;

                import com.medicore.web.Json;

                import java.util.LinkedHashMap;
                import java.util.Map;

                /** One entry of the %s register. */
                public record %s(
                        long id,
                        %s) {

                    /** Cells in the order they are stored on disk. */
                    public String[] encode() {
                        return new String[]{
                                Long.toString(id),
                                %s};
                    }

                    public static %s decode(String[] cells) {
                        return new %s(
                                Long.parseLong(cells[0])%s);
                    }

                    public static %s fromForm(long id, Map<String, String> form) {
                        return new %s(
                                id,
                                %s);
                    }

                    public String toJson() {
                        StringBuilder json = new StringBuilder("{");
                        json.append("\\"id\\":").append(id);
                        %s
                        return json.append('}').toString();
                    }

                    public Map<String, String> toForm() {
                        Map<String, String> form = new LinkedHashMap<>();
                        %s
                        return form;
                    }
                }
                """.formatted(pkg, kind.title.toLowerCase(), p,
                lines(f, 8, x -> "String " + x.name, ","),
                lines(f, 16, x -> x.name, ","),
                p, p, decode, p, p,
                lines(f, 16, x -> "form.getOrDefault(\"" + x.name + "\", \"\").trim()", ","),
                lines(f, 8, x -> "json.append(\",\\\"" + x.name + "\\\":\")\n                .append(Json.quote(" + x.name + "));", ""),
                lines(f, 8, x -> "form.put(\"" + x.name + "\", " + x.name + ");", ""));
    }

    static String service(String pkg, String p, String table, Kind kind) {
        List<Field> f = kind.fields;
        String constants = f.stream().filter(x -> x.type.equals("choice")).map(x ->
                "    public static final List<String> " + x.name.toUpperCase() + "_OPTIONS = List.of("
                        + x.options.stream().map(o -> "\"" + o + "\"").collect(Collectors.joining(", ")) + ");\n")
                .collect(Collectors.joining());
        String sorts = f.stream().map(x -> "            case \"" + x.name + "\" -> "
                + (x.type.equals("int") ? "Comparator.comparingLong(row -> Long.parseLong(row." + x.name + "()));"
                : x.type.equals("money") ? "Comparator.comparing(row -> Validate.amount(row." + x.name + "()));"
                : "Comparator.comparing(" + p + "::" + x.name + ", String.CASE_INSENSITIVE_ORDER);"))
                .collect(Collectors.joining("\n"));
        return """
                package %s;

                import com.medicore.data.Page;
                import com.medicore.data.Table;
                import com.medicore.data.Validate;
                import com.medicore.web.Csv;

                import java.nio.file.Path;
                import java.util.Comparator;
                import java.util.LinkedHashMap;
                import java.util.List;
                import java.util.Locale;
                import java.util.Map;
                import java.util.Optional;

                /** Business rules for %s. */
                public final class %sService {
                %s
                    private final Table<%s> table;

                    public %sService(Path dataDir) {
                        table = new Table<>(dataDir, "%s", %s::encode, %s::decode);
                    }

                    public Map<String, String> validate(Map<String, String> form) {
                        Map<String, String> errors = new LinkedHashMap<>();
                        %s
                        return errors;
                    }

                    private static String value(Map<String, String> form, String key) {
                        return form.getOrDefault(key, "").trim();
                    }

                    public %s create(Map<String, String> form) {
                        requireValid(form);
                        long id = table.nextId();
                        %s row = %s.fromForm(id, form);
                        table.save(id, row);
                        return row;
                    }

                    public Optional<%s> update(long id, Map<String, String> form) {
                        requireValid(form);
                        synchronized (table) {
                            if (table.find(id).isEmpty()) return Optional.empty();
                            %s row = %s.fromForm(id, form);
                            table.save(id, row);
                            return Optional.of(row);
                        }
                    }

                    private void requireValid(Map<String, String> form) {
                        Map<String, String> errors = validate(form);
                        if (!errors.isEmpty()) throw new IllegalArgumentException("Invalid input: " + errors);
                    }

                    public Optional<%s> find(long id) { return table.find(id); }

                    public boolean delete(long id) { return table.delete(id); }

                    public Page<%s> search(String query, String sort, String direction, int page) {
                        String wanted = query.toLowerCase(Locale.ROOT);
                        Comparator<%s> order = order(sort);
                        if ("desc".equals(direction)) order = order.reversed();
                        List<%s> rows = table.all().stream()
                                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                                .sorted(order)
                                .toList();
                        return Page.of(rows, page);
                    }

                    public List<%s> all() { return table.all(); }

                    /** Search plus the drop-down and date-range filters of the list screen. */
                    public Page<%s> search(Map<String, String> filters, int page) {
                        Comparator<%s> order = order(filters.getOrDefault("sort", ""));
                        if ("desc".equals(filters.get("dir"))) order = order.reversed();
                        String wanted = filters.getOrDefault("q", "").toLowerCase(Locale.ROOT);
                        List<%s> rows = table.all().stream()
                                .filter(row -> String.join(" ", row.encode()).toLowerCase(Locale.ROOT).contains(wanted))
                                %s
                                .sorted(order)
                                .toList();
                        return Page.of(rows, page);
                    }

                    private static boolean matches(String wanted, String actual) {
                        return wanted == null || wanted.isEmpty() || wanted.equals(actual);
                    }

                    private static boolean onOrAfter(String from, String date) {
                        return from == null || from.isEmpty() || date.compareTo(from) >= 0;
                    }

                    private static boolean onOrBefore(String to, String date) {
                        return to == null || to.isEmpty() || date.compareTo(to) <= 0;
                    }

                    private static Comparator<%s> order(String sort) {
                        return switch (sort) {
                %s
                            default -> Comparator.comparingLong(%s::id);
                        };
                    }

                    public String exportCsv() {
                        StringBuilder csv = new StringBuilder(Csv.line(
                                "Id",
                                %s));
                        for (%s row : table.all()) {
                            csv.append(Csv.line((Object[]) row.encode()));
                        }
                        return csv.toString();
                    }
                }
                """.formatted(pkg, kind.title.toLowerCase(), p, constants, p, p, table, p, p,
                lines(f, 8, Generate::check, ""),
                p, p, p, p, p, p, p, p, p, p, p, p, p, p, filterLines(f), p, sorts, p,
                lines(f, 16, x -> "\"" + x.label + "\"", ","), p);
    }

    static String views(String pkg, String p, String base, String department, String slug, Kind kind) {
        List<Field> f = kind.fields;
        List<Field> cols = f.subList(0, 4);
        String headers = lines(cols, 8, x -> "html.append(Html.sortHeader(BASE, request,\n                \"" + x.name
                + "\",\n                \"" + x.label + "\"));", "");
        String cells = lines(cols, 12, x -> "html.append(\"<td>\")\n                    .append(Html.esc(row." + x.name
                + "()))\n                    .append(\"</td>\");", "");
        return """
                package %s;

                import com.medicore.core.Access;
                import com.medicore.data.Page;
                import com.medicore.web.Html;
                import com.medicore.web.Request;

                import java.util.Map;

                /** HTML screens for %s. */
                final class %sViews {
                    static final String BASE = "%s";

                    private %sViews() { }

                    static String list(Request request, Page<%s> page) {
                        StringBuilder html = new StringBuilder();
                        html.append("<p><a href=\\"/departments/%s\\">%s</a></p>");
                        html.append("<h1>%s</h1>");
                        html.append(Html.toolbar(BASE, request, "New entry", true));
                        html.append("<p><a href=\\"").append(BASE).append("/report\\">Report</a> | ");
                        if (Access.canCreate(request.session(), BASE)) {
                            html.append("<a href=\\"").append(BASE).append("/import\\">Import CSV</a>");
                        }
                        html.append("</p>");
                        html.append("<form class=\\"filters\\" method=\\"get\\" action=\\"").append(BASE).append("\\">");
                        %s
                        html.append("<button>Apply filters</button></form>");
                        html.append("<table><thead><tr>");
                        %s
                        html.append("<th>Actions</th></tr></thead><tbody>");
                        for (%s row : page.items()) {
                            html.append("<tr>");
                            %s
                            html.append("<td><a href=\\"").append(BASE).append('/').append(row.id()).append("\\">View</a> ");
                            if (Access.canChange(request.session(), BASE)) {
                                html.append("<a href=\\"").append(BASE).append('/').append(row.id()).append("/edit\\">Edit</a>");
                            }
                            html.append("</td></tr>");
                        }
                        if (page.items().isEmpty()) {
                            html.append("<tr><td colspan=\\"5\\">No records found</td></tr>");
                        }
                        html.append("</tbody></table>");
                        html.append(Html.pager(BASE, request, page.number(), page.pages(), page.total()));
                        return Html.page(request, "%s", html.toString());
                    }

                    static String detail(Request request, %s row) {
                        StringBuilder html = new StringBuilder();
                        html.append("<h1>%s #").append(row.id()).append("</h1><dl class=\\"card\\">");
                        %s
                        html.append("</dl><p>");
                        if (Access.canChange(request.session(), BASE)) {
                            html.append("<a class=\\"button\\" href=\\"").append(BASE).append('/').append(row.id()).append("/edit\\">Edit</a> ");
                        }
                        html.append("<a class=\\"button ghost\\" href=\\"").append(BASE).append("\\">Back to list</a> ");
                        html.append("<a class=\\"button ghost\\" href=\\"").append(BASE).append('/').append(row.id()).append("/print\\">Print view</a> ");
                        if (request.session().isAdmin()) {
                            html.append(Html.postButton(request, BASE + "/" + row.id() + "/delete", "Delete", "danger",
                                    "Delete this entry?"));
                        }
                        html.append("</p>");
                        return Html.page(request, "%s", html.toString());
                    }

                    static String print(Request request, %s row) {
                        StringBuilder html = new StringBuilder();
                        html.append("<p class=\\"noprint\\"><a href=\\"").append(BASE).append('/').append(row.id()).append("\\">Back to entry</a></p>");
                        html.append("<h1>%s</h1><h2>%s, entry #").append(row.id()).append("</h2>");
                        html.append("<table><tbody>");
                        %s
                        html.append("</tbody></table><p>Signature: ____________________</p>");
                        html.append("<p class=\\"noprint\\">Use your browser's Print command (Ctrl+P).</p>");
                        return Html.page(request, "Print", html.toString());
                    }

                    static String form(Request request, long id, Map<String, String> values, Map<String, String> errors) {
                        String title = id == 0 ? "New entry" : "Edit entry";
                        String action = id == 0 ? BASE + "/new" : BASE + "/" + id + "/edit";
                        StringBuilder html = new StringBuilder();
                        html.append("<h1>").append(title).append(" - %s</h1>");
                        html.append("<form class=\\"card\\" method=\\"post\\" action=\\"").append(action).append("\\">");
                        html.append(Html.csrf(request));
                        %s
                        html.append("<button>Save</button> ");
                        html.append("<a class=\\"button ghost\\" href=\\"").append(BASE).append("\\">Cancel</a></form>");
                        return Html.page(request, title, html.toString());
                    }
                }
                """.formatted(pkg, kind.title.toLowerCase(), p, base, p, p, slug, department,
                department + " " + kind.title.toLowerCase(), filterInputs(f, p), headers, p, cells, kind.title, p, kind.title,
                lines(f, 8, x -> "html.append(Html.row(\"" + x.label + "\",\n                row." + x.name + "()));", ""),
                kind.title,
                p, department, kind.title,
                lines(f, 8, x -> "html.append(\"<tr><th>" + x.label + "</th><td>\")\n                .append(Html.esc(row." + x.name + "()))\n                .append(\"</td></tr>\");", ""),
                kind.title,
                lines(f, 8, x -> input(x, p), ""));
    }

    static String controller(String pkg, String p, String base, Kind kind) {
        return """
                package %s;

                import com.medicore.web.Html;
                import com.medicore.web.NotFoundException;
                import com.medicore.web.Request;
                import com.medicore.web.Response;
                import com.medicore.web.Router;

                import java.nio.file.Path;
                import java.util.LinkedHashMap;
                import java.util.Map;

                /** HTTP routes for %s. */
                public final class %sController {
                    private final %sService service;

                    public %sController(Path dataDir) {
                        service = new %sService(dataDir);
                    }

                    public void register(Router router) {
                        new %sApi(service).register(router);
                        String base = %sViews.BASE;
                        router.get(base, this::list);
                        router.get(base + "/new", this::newForm);
                        router.post(base + "/new", this::create);
                        router.get(base + "/export.csv", this::export);
                        router.get(base + "/report", this::report);
                        router.get(base + "/import", this::importForm);
                        router.post(base + "/import", this::importRows);
                        router.get(base + "/{id}/print", this::print);
                        router.get(base + "/{id}", this::show);
                        router.get(base + "/{id}/edit", this::editForm);
                        router.post(base + "/{id}/edit", this::update);
                        router.post(base + "/{id}/delete", this::delete);
                    }

                    private Response list(Request request) {
                        return Response.html(%sViews.list(request, service.search(request.query(), request.page())));
                    }

                    private Response newForm(Request request) {
                        return Response.html(%sViews.form(request, 0, Map.of(), Map.of()));
                    }

                    private Response create(Request request) {
                        Map<String, String> values = new LinkedHashMap<>(request.form());
                        Map<String, String> errors = service.validate(values);
                        if (!errors.isEmpty()) {
                            return Response.html(422, %sViews.form(request, 0, values, errors));
                        }
                        %s row = service.create(values);
                        request.session().flash("Entry saved");
                        return Response.redirect(%sViews.BASE + "/" + row.id());
                    }

                    private Response show(Request request) {
                        %s row = service.find(request.id()).orElseThrow(NotFoundException::new);
                        return Response.html(%sViews.detail(request, row));
                    }

                    private Response editForm(Request request) {
                        %s row = service.find(request.id()).orElseThrow(NotFoundException::new);
                        return Response.html(%sViews.form(request, row.id(), row.toForm(), Map.of()));
                    }

                    private Response update(Request request) {
                        long id = request.id();
                        service.find(id).orElseThrow(NotFoundException::new);
                        Map<String, String> values = new LinkedHashMap<>(request.form());
                        Map<String, String> errors = service.validate(values);
                        if (!errors.isEmpty()) {
                            return Response.html(422, %sViews.form(request, id, values, errors));
                        }
                        service.update(id, values).orElseThrow(NotFoundException::new);
                        request.session().flash("Entry updated");
                        return Response.redirect(%sViews.BASE + "/" + id);
                    }

                    private Response delete(Request request) {
                        if (!request.session().isAdmin()) {
                            return Response.html(403, Html.page(request, "Not allowed",
                                    "<h1>Only an administrator can delete records</h1>"));
                        }
                        if (!service.delete(request.id())) {
                            throw new NotFoundException();
                        }
                        request.session().flash("Entry deleted");
                        return Response.redirect(%sViews.BASE);
                    }

                    private Response report(Request request) {
                        return Response.html(Html.page(request, "Report",
                                %sReport.of(service.all()).toHtml(%sViews.BASE)));
                    }

                    private Response print(Request request) {
                        %s row = service.find(request.id()).orElseThrow(NotFoundException::new);
                        return Response.html(%sViews.print(request, row));
                    }

                    private Response importForm(Request request) {
                        return Response.html(%sImporter.page(request, %sViews.BASE, "", java.util.List.of()));
                    }

                    private Response importRows(Request request) {
                        String csv = request.form("csv");
                        %sImporter.Result result = new %sImporter(service).run(csv);
                        if (!result.problems().isEmpty()) {
                            return Response.html(422, %sImporter.page(request, %sViews.BASE, csv, result.problems()));
                        }
                        request.session().flash("Imported " + result.imported() + " row(s)");
                        return Response.redirect(%sViews.BASE);
                    }

                    private Response export(Request request) {
                        return Response.csv("%s.csv", service.exportCsv());
                    }
                }
                """.formatted(pkg, kind.title.toLowerCase(), p, p, p, p, p, p, p, p, p, p, p, p, p, p, p, p, p, p, p, p, p, p, p, p, p, p, p, p, p, kind.slug);
    }

    static String test(String pkg, String p, Kind kind) {
        List<Field> f = kind.fields;
        return """
                package %s;

                import com.medicore.Check;

                import java.nio.file.Path;
                import java.util.LinkedHashMap;
                import java.util.Map;

                /** Create, read, search, update, delete and reload checks for %s. */
                public final class %sTest {
                    private %sTest() { }

                    private static Map<String, String> first() {
                        Map<String, String> form = new LinkedHashMap<>();
                        %s
                        return form;
                    }

                    private static Map<String, String> second() {
                        Map<String, String> form = new LinkedHashMap<>();
                        %s
                        return form;
                    }

                    public static void run(Path dataDir) {
                        %sService service = new %sService(dataDir);
                        Check.that(service.validate(first()).isEmpty(), "%s: valid input accepted");
                        Check.that(service.validate(Map.of()).size() == %d, "%s: empty form rejected field by field");

                        %s created = service.create(first());
                        Check.that(service.find(created.id()).orElseThrow().equals(created), "%s: create then find");
                        Check.that(%s.decode(created.encode()).equals(created), "%s: encode and decode");
                        Check.that(created.toForm().equals(first()), "%s: form round trip");

                        %s changed = service.update(created.id(), second()).orElseThrow();
                        %s
                        Check.that(new %sService(dataDir).find(created.id()).orElseThrow().equals(changed),
                                "%s: survives a reload");

                        Check.that(service.search("", "%s", "asc", 1).total() == 1, "%s: listed");
                        Check.that(service.search("no-such-text", "", "", 1).total() == 0, "%s: search filters");
                        Check.that(service.exportCsv().lines().count() == 2, "%s: CSV has a header and one row");

                        %sReport report = %sReport.of(service.all());
                        Check.that(report.count() == 1, "%s: report counts rows");
                        %s
                        Check.that(report.toHtml("/x").contains("Total entries"), "%s: report renders");

                        Map<String, String> filters = new LinkedHashMap<>();
                        %s
                        Check.that(service.search(filters, 1).total() == 1, "%s: filters keep a match");
                        filters.put("q", "no-such-text");
                        Check.that(service.search(filters, 1).total() == 0, "%s: filters drop a mismatch");

                        %sImporter importer = new %sImporter(service);
                        String sheet = importer.template() + com.medicore.web.Csv.line(first().values().toArray());
                        Check.that(importer.run(sheet).imported() == 1, "%s: import one row");
                        Check.that(!importer.run("wrong,header\\n1,2").problems().isEmpty(), "%s: bad header refused");
                        Check.that(!importer.run(importer.template() + "only-one-cell").problems().isEmpty(), "%s: bad row refused");
                        Check.that(service.all().size() == 2, "%s: refused imports add nothing");
                        service.all().stream().filter(row -> row.id() != created.id()).forEach(row -> service.delete(row.id()));

                        Check.that(service.delete(created.id()), "%s: delete");
                        Check.that(service.find(created.id()).isEmpty(), "%s: gone after delete");
                        Check.that(service.update(created.id(), second()).isEmpty(), "%s: no update after delete");
                    }
                }
                """.formatted(pkg, kind.title.toLowerCase(), p, p,
                lines(f, 8, x -> "form.put(\"" + x.name + "\", \"" + sample(x, 1) + "\");", ""),
                lines(f, 8, x -> "form.put(\"" + x.name + "\", \"" + sample(x, 2) + "\");", ""),
                p, p, p, f.size(), p, p, p, p, p, p, p,
                lines(f, 8, x -> "Check.that(changed." + x.name + "().equals(\"" + sample(x, 2) + "\"),\n                \""
                        + p + ": " + x.name + " updated\");", ""),
                p, p, f.get(0).name, p, p,
                p, p, p, p, reportChecks(f, p), p, filterChecks(f), p, p, p, p, p, p, p, p,
                p, p, p);
    }

    static Field dateField(List<Field> f) {
        return f.stream().filter(x -> x.type.equals("date")).findFirst().orElse(null);
    }

    static String filterLines(List<Field> f) {
        List<String> out = new ArrayList<>();
        for (Field x : f) if (x.type.equals("choice"))
            out.add(".filter(row -> matches(filters.get(\"" + x.name + "\"),\n                        row." + x.name + "()))");
        Field d = dateField(f);
        if (d != null) {
            out.add(".filter(row -> onOrAfter(filters.get(\"from\"),\n                        row." + d.name + "()))");
            out.add(".filter(row -> onOrBefore(filters.get(\"to\"),\n                        row." + d.name + "()))");
        }
        return String.join("\n                ", out);
    }

    static String filterInputs(List<Field> f, String p) {
        List<String> out = new ArrayList<>();
        out.add("html.append(\"<input type=\\\"hidden\\\" name=\\\"q\\\" value=\\\"\")\n                .append(Html.esc(request.query(\"q\")))\n                .append(\"\\\">\");");
        for (Field x : f) if (x.type.equals("choice"))
            out.add("html.append(\"<div class=\\\"field\\\"><label>" + x.label + "</label><select name=\\\"" + x.name
                    + "\\\"><option value=\\\"\\\">All</option>\");\n        for (String option : " + p + "Service."
                    + x.name.toUpperCase() + "_OPTIONS) {\n            html.append(\"<option\")\n                    .append(option.equals(request.query(\""
                    + x.name + "\")) ? \" selected\" : \"\")\n                    .append('>')\n                    .append(Html.esc(option))\n                    .append(\"</option>\");\n        }\n        html.append(\"</select></div>\");");
        if (dateField(f) != null) for (String[] range : new String[][]{{"from", "From date"}, {"to", "To date"}})
            out.add("html.append(\"<div class=\\\"field\\\"><label>" + range[1] + "</label><input type=\\\"date\\\" name=\\\""
                    + range[0] + "\\\" value=\\\"\")\n                .append(Html.esc(request.query(\"" + range[0]
                    + "\")))\n                .append(\"\\\"></div>\");");
        return String.join("\n        ", out);
    }

    static String filterChecks(List<Field> f) {
        List<String> out = new ArrayList<>();
        for (Field x : f) if (x.type.equals("choice")) out.add("filters.put(\"" + x.name + "\", \"" + sample(x, 2) + "\");");
        Field d = dateField(f);
        if (d != null) {
            out.add("filters.put(\"from\", \"" + sample(d, 2) + "\");");
            out.add("filters.put(\"to\", \"" + sample(d, 2) + "\");");
        }
        return String.join("\n        ", out);
    }

    static String reportChecks(List<Field> f, String p) {
        List<String> out = new ArrayList<>();
        for (Field x : f) {
            if (x.type.equals("int") || x.type.equals("money"))
                out.add("Check.that(report." + x.name + "Total().compareTo(new java.math.BigDecimal(\"" + sample(x, 2)
                        + "\")) == 0,\n                \"" + p + ": total of " + x.name + "\");");
            if (x.type.equals("choice"))
                out.add("Check.that(report." + x.name + "Counts().get(\"" + sample(x, 2) + "\") == 1L,\n                \""
                        + p + ": count by " + x.name + "\");");
        }
        return String.join("\n        ", out);
    }

    static String report(String pkg, String p, Kind kind) {
        List<String> params = new ArrayList<>(List.of("int count"));
        List<String> compute = new ArrayList<>();
        List<String> args = new ArrayList<>(List.of("rows.size()"));
        List<String> html = new ArrayList<>();
        for (Field x : kind.fields) {
            String n = x.name;
            if (x.type.equals("int") || x.type.equals("money")) {
                params.add("BigDecimal " + n + "Total");
                params.add("BigDecimal " + n + "Average");
                params.add("BigDecimal " + n + "Highest");
                compute.add("BigDecimal " + n + "Total = BigDecimal.ZERO;\n        BigDecimal " + n + "Highest = BigDecimal.ZERO;\n        for ("
                        + p + " row : rows) {\n            BigDecimal value = Validate.amount(row." + n + "());\n            "
                        + n + "Total = " + n + "Total.add(value);\n            " + n + "Highest = " + n
                        + "Highest.max(value);\n        }\n        BigDecimal " + n + "Average = average(" + n + "Total, rows.size());");
                args.add(n + "Total");
                args.add(n + "Average");
                args.add(n + "Highest");
                html.add("html.append(\"<h2>" + x.label + "</h2><dl class=\\\"card\\\">\");\n        html.append(Html.row(\"Total\", "
                        + n + "Total));\n        html.append(Html.row(\"Average\", " + n + "Average));\n        html.append(Html.row(\"Highest\", "
                        + n + "Highest));\n        html.append(\"</dl>\");");
            }
            if (x.type.equals("choice") || x.type.equals("date")) {
                boolean date = x.type.equals("date");
                String map = n + (date ? "ByMonth" : "Counts");
                params.add("Map<String, Long> " + map);
                String init = date ? "" : "\n        for (String option : " + p + "Service." + n.toUpperCase()
                        + "_OPTIONS) {\n            " + map + ".put(option, 0L);\n        }";
                compute.add("Map<String, Long> " + map + " = new " + (date ? "TreeMap" : "LinkedHashMap") + "<>();" + init
                        + "\n        for (" + p + " row : rows) {\n            " + map + ".merge(row." + n + "()"
                        + (date ? ".substring(0, 7)" : "") + ", 1L, Long::sum);\n        }");
                args.add(map);
                html.add("html.append(table(\"" + x.label + (date ? " by month" : "") + "\",\n                " + map + "));");
            }
        }
        return """
                package %s;

                import com.medicore.data.Validate;
                import com.medicore.web.Html;

                import java.math.BigDecimal;
                import java.math.RoundingMode;
                import java.util.LinkedHashMap;
                import java.util.List;
                import java.util.Map;
                import java.util.TreeMap;

                /** Totals and breakdowns for %s. */
                public record %sReport(
                        %s) {

                    public static %sReport of(List<%s> rows) {
                        %s
                        return new %sReport(
                                %s);
                    }

                    private static BigDecimal average(BigDecimal total, int count) {
                        return count == 0 ? BigDecimal.ZERO
                                : total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
                    }

                    private static String table(String title, Map<String, Long> counts) {
                        StringBuilder html = new StringBuilder("<h2>").append(Html.esc(title))
                                .append("</h2><table><thead><tr><th>Value</th><th>Entries</th></tr></thead><tbody>");
                        counts.forEach((key, value) -> html.append("<tr><td>").append(Html.esc(key))
                                .append("</td><td>").append(value).append("</td></tr>"));
                        return html.append("</tbody></table>").toString();
                    }

                    public String toHtml(String base) {
                        StringBuilder html = new StringBuilder();
                        html.append("<p><a href=\\"").append(base).append("\\">Back to list</a></p>");
                        html.append("<h1>%s report</h1>");
                        html.append("<p>Total entries: <strong>").append(count).append("</strong></p>");
                        %s
                        return html.toString();
                    }
                }
                """.formatted(pkg, kind.title.toLowerCase(), p, String.join(",\n        ", params), p, p,
                String.join("\n        ", compute), p, String.join(",\n                ", args), kind.title,
                String.join("\n        ", html));
    }

    static String importer(String pkg, String p, Kind kind) {
        List<Field> f = kind.fields;
        StringBuilder puts = new StringBuilder();
        for (int i = 0; i < f.size(); i++)
            puts.append("form.put(\"").append(f.get(i).name).append("\",\n                    cells.get(").append(i)
                    .append(").trim());\n            ");
        return """
                package %s;

                import com.medicore.web.Csv;
                import com.medicore.web.Html;
                import com.medicore.web.Request;

                import java.util.ArrayList;
                import java.util.LinkedHashMap;
                import java.util.List;
                import java.util.Map;

                /** All-or-nothing CSV import for %s. */
                public final class %sImporter {
                    public record Result(int imported, List<String> problems) { }

                    private static final List<String> HEADER = List.of(
                            %s);

                    private final %sService service;

                    public %sImporter(%sService service) {
                        this.service = service;
                    }

                    public String template() {
                        return Csv.line(HEADER.toArray());
                    }

                    public Result run(String text) {
                        List<List<String>> rows;
                        try {
                            rows = Csv.parse(text);
                        } catch (IllegalArgumentException e) {
                            return new Result(0, List.of(e.getMessage()));
                        }
                        if (rows.size() < 2 || !rows.get(0).equals(HEADER)) {
                            return new Result(0, List.of("Start with this header line, then add rows: " + String.join(",", HEADER)));
                        }
                        List<Map<String, String>> forms = new ArrayList<>();
                        List<String> problems = new ArrayList<>();
                        for (int line = 1; line < rows.size(); line++) {
                            List<String> cells = rows.get(line);
                            if (cells.size() != HEADER.size()) {
                                problems.add("Row " + line + ": expected " + HEADER.size() + " values");
                                continue;
                            }
                            Map<String, String> form = new LinkedHashMap<>();
                            %s
                            Map<String, String> errors = service.validate(form);
                            if (errors.isEmpty()) forms.add(form);
                            else problems.add("Row " + line + ": " + errors);
                        }
                        if (!problems.isEmpty()) return new Result(0, problems);
                        forms.forEach(service::create);
                        return new Result(forms.size(), List.of());
                    }

                    static String page(Request request, String base, String csv, List<String> problems) {
                        StringBuilder html = new StringBuilder("<h1>Import %s</h1>");
                        problems.forEach(problem -> html.append("<p class=\\"error\\">").append(Html.esc(problem)).append("</p>"));
                        html.append("<p class=\\"hint\\">Paste CSV text with this header: ")
                                .append(Html.esc(String.join(",", HEADER))).append("</p>");
                        html.append("<form class=\\"card\\" method=\\"post\\" action=\\"").append(base).append("/import\\">");
                        html.append(Html.csrf(request));
                        html.append(Html.field("csv", "CSV text", "textarea",
                                csv.isEmpty() ? String.join(",", HEADER) + "\\n" : csv, null, true));
                        html.append("<button>Import</button> <a class=\\"button ghost\\" href=\\"").append(base).append("\\">Cancel</a></form>");
                        return Html.page(request, "Import", html.toString());
                    }
                }
                """.formatted(pkg, kind.title.toLowerCase(), p,
                lines(f, 12, x -> "\"" + x.name + "\"", ","), p, p, p, puts.toString().strip(), kind.title.toLowerCase());
    }

    static String api(String pkg, String p, String base, Kind kind) {
        return """
                package %s;

                import com.medicore.data.Page;
                import com.medicore.web.Json;
                import com.medicore.web.NotFoundException;
                import com.medicore.web.Request;
                import com.medicore.web.Response;
                import com.medicore.web.Router;

                import java.util.LinkedHashMap;
                import java.util.Map;
                import java.util.stream.Collectors;

                /** REST endpoints for %s. */
                public final class %sApi {
                    static final String BASE = "%s";

                    private final %sService service;

                    public %sApi(%sService service) {
                        this.service = service;
                    }

                    public void register(Router router) {
                        router.get(BASE, this::list);
                        router.get(BASE + "/{id}", this::read);
                        router.post(BASE, this::create);
                        router.put(BASE + "/{id}", this::update);
                        router.delete(BASE + "/{id}", this::delete);
                    }

                    private Response list(Request request) {
                        Page<%s> page = service.search(request.query(), request.page());
                        String items = page.items().stream().map(%s::toJson).collect(Collectors.joining(","));
                        return Response.json(200, "{\\"page\\":" + page.number() + ",\\"pages\\":" + page.pages()
                                + ",\\"total\\":" + page.total() + ",\\"items\\":[" + items + "]}");
                    }

                    private Response read(Request request) {
                        %s row = service.find(request.id()).orElseThrow(NotFoundException::new);
                        return Response.json(200, row.toJson());
                    }

                    private Response create(Request request) {
                        Map<String, String> values = new LinkedHashMap<>(Json.parse(request.body()));
                        Map<String, String> errors = service.validate(values);
                        if (!errors.isEmpty()) return Response.json(422, Json.object(errors));
                        return Response.json(201, service.create(values).toJson());
                    }

                    private Response update(Request request) {
                        service.find(request.id()).orElseThrow(NotFoundException::new);
                        Map<String, String> values = new LinkedHashMap<>(Json.parse(request.body()));
                        Map<String, String> errors = service.validate(values);
                        if (!errors.isEmpty()) return Response.json(422, Json.object(errors));
                        %s row = service.update(request.id(), values).orElseThrow(NotFoundException::new);
                        return Response.json(200, row.toJson());
                    }

                    private Response delete(Request request) {
                        if (!request.session().isAdmin()) return Response.json(403, "{\\"error\\":\\"Administrators only\\"}");
                        if (!service.delete(request.id())) throw new NotFoundException();
                        return Response.json(200, "{\\"deleted\\":true}");
                    }
                }
                """.formatted(pkg, kind.title.toLowerCase(), p, base, p, p, p, p, p, p, p);
    }

    static String registry(List<String> departments) {
        String calls = departments.stream().map(d -> {
            String n = d.replace(" ", "");
            return "        com.medicore.modules." + n.toLowerCase() + "." + n + "Module.register(router, dataDir);\n";
        }).collect(Collectors.joining());
        String names = departments.stream().map(d -> "\"" + d + "\"").collect(Collectors.joining(",\n            "));
        return """
                package com.medicore.modules;

                import com.medicore.core.Access;
                import com.medicore.web.Html;
                import com.medicore.web.Response;
                import com.medicore.web.Router;

                import java.nio.file.Path;
                import java.util.List;

                public final class Registry {
                    public static final List<String> DEPARTMENTS = List.of(
                            %s);

                    private Registry() { }

                    public static void register(Router router, Path dataDir) {
                        router.get("/departments", request -> {
                            StringBuilder html = new StringBuilder("<h1>Departments</h1>"
                                    + "<p><input id=\\"filter\\" placeholder=\\"Filter departments\\"></p><div class=\\"grid\\">");
                            for (String name : DEPARTMENTS) {
                                String slug = name.toLowerCase().replace(' ', '-');
                                if (Access.inDepartment(request.session(), slug)) {
                                    html.append("<a class=\\"card tile\\" data-name=\\"").append(name)
                                            .append("\\" href=\\"/departments/").append(slug).append("\\">")
                                            .append(name).append("</a>");
                                }
                            }
                            return Response.html(Html.page(request, "Departments", html.append("</div>").toString()));
                        });
                %s    }
                }
                """.formatted(names, calls);
    }

    static String allTests(List<String> departments) {
        String calls = departments.stream().map(d -> {
            String n = d.replace(" ", "");
            return "        com.medicore.modules." + n.toLowerCase() + "." + n + "Tests.run(dataDir);\n";
        }).collect(Collectors.joining());
        return """
                package com.medicore.modules;

                import java.nio.file.Path;

                public final class AllModuleTests {
                    private AllModuleTests() { }

                    public static void run(Path dataDir) {
                %s    }
                }
                """.formatted(calls);
    }
}
