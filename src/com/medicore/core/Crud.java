package com.medicore.core;

import com.medicore.data.Page;
import com.medicore.data.Table;
import com.medicore.web.Csv;
import com.medicore.web.Html;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;
import com.medicore.web.Session;
import com.medicore.web.NotFoundException;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** List, view, create, edit and delete screens shared by the four core records. */
abstract class Crud<T> {
    final String base;
    final String singular;
    final Table<T> table;

    Crud(String base, String singular, Table<T> table) {
        this.base = base;
        this.singular = singular;
        this.table = table;
    }

    abstract List<String> columns();
    abstract List<String> cells(T row);
    abstract Map<String, String> toForm(T row);
    abstract Map<String, String> validate(Map<String, String> form, long id);
    abstract T fromForm(long id, Map<String, String> form);
    abstract String inputs(Map<String, String> form, Map<String, String> errors);

    /** Lets a screen hide records that belong to someone else. */
    boolean visible(Session session, T row) { return true; }

    /** Returns a reason when the record must not be deleted. */
    String deleteBlocker(long id) { return null; }
    String extraActions(Request request, T row) { return ""; }

    final void register(Router router) {
        router.get(base, this::list);
        router.get(base + "/new", r -> form(r, 0, new LinkedHashMap<>(), Map.of()));
        router.post(base + "/new", r -> submit(r, 0));
        router.get(base + "/export.csv", this::export);
        router.get(base + "/{id}", this::show);
        router.get(base + "/{id}/edit", r -> {
            if (!visible(r.session(), require(r.id()))) throw new NotFoundException();
            return form(r, r.id(), toForm(require(r.id())), Map.of());
        });
        router.post(base + "/{id}/edit", r -> {
            require(r.id());
            return submit(r, r.id());
        });
        router.post(base + "/{id}/delete", this::delete);
    }

    final T require(long id) { return table.find(id).orElseThrow(NotFoundException::new); }

    private long idOf(T row) { return Long.parseLong(toFormId(row)); }
    abstract String toFormId(T row);

    private Response list(Request request) {
        String q = request.query("q").toLowerCase(Locale.ROOT);
        List<T> rows = table.all().stream()
                .filter(row -> visible(request.session(), row))
                .filter(row -> String.join(" ", cells(row)).toLowerCase(Locale.ROOT).contains(q))
                .sorted(order(request))
                .toList();
        Page<T> page = Page.of(rows, request.page());
        StringBuilder body = new StringBuilder("<h1>").append(singular).append("s</h1>")
                .append(Html.toolbar(base, request, "New " + singular.toLowerCase(Locale.ROOT), true))
                .append("<table><thead><tr>");
        for (int i = 0; i < columns().size(); i++)
            body.append(Html.sortHeader(base, request, "c" + i, columns().get(i)));
        body.append("<th>Actions</th></tr></thead><tbody>");
        for (T row : page.items()) {
            body.append("<tr>");
            cells(row).forEach(cell -> body.append("<td>").append(Html.esc(cell)).append("</td>"));
            body.append("<td><a href=\"").append(base).append('/').append(idOf(row)).append("\">View</a> ");
            if (Access.canChange(request.session(), base))
                body.append("<a href=\"").append(base).append('/').append(idOf(row)).append("/edit\">Edit</a>");
            body.append("</td></tr>");
        }
        if (page.items().isEmpty())
            body.append("<tr><td colspan=\"").append(columns().size() + 1).append("\">No records found</td></tr>");
        body.append("</tbody></table>").append(Html.pager(base, request, page.number(), page.pages(), page.total()));
        return Response.html(Html.page(request, singular + "s", body.toString()));
    }

    private Comparator<T> order(Request request) {
        Comparator<T> byId = Comparator.comparingLong(this::idOf);
        for (int i = 0; i < columns().size(); i++) {
            if (!request.query("sort").equals("c" + i)) continue;
            int column = i;
            Comparator<T> chosen = Comparator.comparing(row -> cells(row).get(column), String.CASE_INSENSITIVE_ORDER);
            return "desc".equals(request.query("dir")) ? chosen.reversed() : chosen;
        }
        return byId.reversed();
    }

    private Response show(Request request) {
        T row = require(request.id());
        if (!visible(request.session(), row)) throw new NotFoundException();
        StringBuilder body = new StringBuilder("<h1>").append(singular).append(" #").append(request.id())
                .append("</h1><dl class=\"card\">");
        for (int i = 0; i < columns().size(); i++) body.append(Html.row(columns().get(i), cells(row).get(i)));
        body.append("</dl><p>");
        if (Access.canChange(request.session(), base))
            body.append("<a class=\"button\" href=\"").append(base).append('/').append(request.id()).append("/edit\">Edit</a> ");
        body.append("<a class=\"button ghost\" href=\"").append(base).append("\">Back to list</a> ")
            .append(extraActions(request, row));
        if (request.session().isAdmin())
            body.append(Html.postButton(request, base + "/" + request.id() + "/delete", "Delete", "danger",
                    "Delete this " + singular.toLowerCase(Locale.ROOT) + "?"));
        body.append("</p>");
        return Response.html(Html.page(request, singular, body.toString()));
    }

    private Response form(Request request, long id, Map<String, String> values, Map<String, String> errors) {
        String title = (id == 0 ? "New " : "Edit ") + singular.toLowerCase(Locale.ROOT);
        String action = id == 0 ? base + "/new" : base + "/" + id + "/edit";
        String body = "<h1>" + title + "</h1><form class=\"card\" method=\"post\" action=\"" + action + "\">"
                + Html.csrf(request) + inputs(values, errors) + "<button>Save</button> <a class=\"button ghost\" href=\""
                + base + "\">Cancel</a></form>";
        return Response.html(errors.isEmpty() ? 200 : 422, Html.page(request, title, body));
    }

    private Response submit(Request request, long id) {
        synchronized (table) {
            Map<String, String> values = new LinkedHashMap<>();
            request.form().forEach((key, value) -> values.put(key, value.trim()));
            Map<String, String> errors = validate(values, id);
            if (!errors.isEmpty()) return form(request, id, values, errors);
            long saved = id == 0 ? table.nextId() : id;
            table.save(saved, fromForm(saved, values));
            request.session().flash(singular + " saved");
            return Response.redirect(base + "/" + saved);
        }
    }

    private Response delete(Request request) {
        require(request.id());
        if (!request.session().isAdmin()) return Response.html(403, Html.page(request, "Not allowed",
                "<h1>Only an administrator can delete records</h1>"));
        String blocker = deleteBlocker(request.id());
        if (blocker != null) {
            request.session().flash(blocker);
            return Response.redirect(base + "/" + request.id());
        }
        table.delete(request.id());
        request.session().flash(singular + " deleted");
        return Response.redirect(base);
    }

    private Response export(Request request) {
        StringBuilder csv = new StringBuilder(Csv.line(columns().toArray()));
        table.all().stream().filter(row -> visible(request.session(), row))
                .forEach(row -> csv.append(Csv.line(cells(row).toArray())));
        return Response.csv(base.substring(1) + ".csv", csv.toString());
    }
}
