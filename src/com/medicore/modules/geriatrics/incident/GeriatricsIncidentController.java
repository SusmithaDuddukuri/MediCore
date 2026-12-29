package com.medicore.modules.geriatrics.incident;

import com.medicore.web.Html;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** HTTP routes for incident reports. */
public final class GeriatricsIncidentController {
    private final GeriatricsIncidentService service;

    public GeriatricsIncidentController(Path dataDir) {
        service = new GeriatricsIncidentService(dataDir);
    }

    public void register(Router router) {
        new GeriatricsIncidentApi(service).register(router);
        String base = GeriatricsIncidentViews.BASE;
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
        return Response.html(GeriatricsIncidentViews.list(request, service.search(request.query(), request.page())));
    }

    private Response newForm(Request request) {
        return Response.html(GeriatricsIncidentViews.form(request, 0, Map.of(), Map.of()));
    }

    private Response create(Request request) {
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, GeriatricsIncidentViews.form(request, 0, values, errors));
        }
        GeriatricsIncident row = service.create(values);
        request.session().flash("Entry saved");
        return Response.redirect(GeriatricsIncidentViews.BASE + "/" + row.id());
    }

    private Response show(Request request) {
        GeriatricsIncident row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(GeriatricsIncidentViews.detail(request, row));
    }

    private Response editForm(Request request) {
        GeriatricsIncident row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(GeriatricsIncidentViews.form(request, row.id(), row.toForm(), Map.of()));
    }

    private Response update(Request request) {
        long id = request.id();
        service.find(id).orElseThrow(NotFoundException::new);
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, GeriatricsIncidentViews.form(request, id, values, errors));
        }
        service.update(id, values).orElseThrow(NotFoundException::new);
        request.session().flash("Entry updated");
        return Response.redirect(GeriatricsIncidentViews.BASE + "/" + id);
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
        return Response.redirect(GeriatricsIncidentViews.BASE);
    }

    private Response report(Request request) {
        return Response.html(Html.page(request, "Report",
                GeriatricsIncidentReport.of(service.all()).toHtml(GeriatricsIncidentViews.BASE)));
    }

    private Response print(Request request) {
        GeriatricsIncident row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(GeriatricsIncidentViews.print(request, row));
    }

    private Response importForm(Request request) {
        return Response.html(GeriatricsIncidentImporter.page(request, GeriatricsIncidentViews.BASE, "", java.util.List.of()));
    }

    private Response importRows(Request request) {
        String csv = request.form("csv");
        GeriatricsIncidentImporter.Result result = new GeriatricsIncidentImporter(service).run(csv);
        if (!result.problems().isEmpty()) {
            return Response.html(422, GeriatricsIncidentImporter.page(request, GeriatricsIncidentViews.BASE, csv, result.problems()));
        }
        request.session().flash("Imported " + result.imported() + " row(s)");
        return Response.redirect(GeriatricsIncidentViews.BASE);
    }

    private Response export(Request request) {
        return Response.csv("incidents.csv", service.exportCsv());
    }
}
