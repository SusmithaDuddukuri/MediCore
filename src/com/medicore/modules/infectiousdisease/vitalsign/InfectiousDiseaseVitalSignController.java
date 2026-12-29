package com.medicore.modules.infectiousdisease.vitalsign;

import com.medicore.web.Html;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** HTTP routes for vital signs. */
public final class InfectiousDiseaseVitalSignController {
    private final InfectiousDiseaseVitalSignService service;

    public InfectiousDiseaseVitalSignController(Path dataDir) {
        service = new InfectiousDiseaseVitalSignService(dataDir);
    }

    public void register(Router router) {
        new InfectiousDiseaseVitalSignApi(service).register(router);
        String base = InfectiousDiseaseVitalSignViews.BASE;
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
        return Response.html(InfectiousDiseaseVitalSignViews.list(request, service.search(request.query(), request.page())));
    }

    private Response newForm(Request request) {
        return Response.html(InfectiousDiseaseVitalSignViews.form(request, 0, Map.of(), Map.of()));
    }

    private Response create(Request request) {
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, InfectiousDiseaseVitalSignViews.form(request, 0, values, errors));
        }
        InfectiousDiseaseVitalSign row = service.create(values);
        request.session().flash("Entry saved");
        return Response.redirect(InfectiousDiseaseVitalSignViews.BASE + "/" + row.id());
    }

    private Response show(Request request) {
        InfectiousDiseaseVitalSign row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(InfectiousDiseaseVitalSignViews.detail(request, row));
    }

    private Response editForm(Request request) {
        InfectiousDiseaseVitalSign row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(InfectiousDiseaseVitalSignViews.form(request, row.id(), row.toForm(), Map.of()));
    }

    private Response update(Request request) {
        long id = request.id();
        service.find(id).orElseThrow(NotFoundException::new);
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, InfectiousDiseaseVitalSignViews.form(request, id, values, errors));
        }
        service.update(id, values).orElseThrow(NotFoundException::new);
        request.session().flash("Entry updated");
        return Response.redirect(InfectiousDiseaseVitalSignViews.BASE + "/" + id);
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
        return Response.redirect(InfectiousDiseaseVitalSignViews.BASE);
    }

    private Response report(Request request) {
        return Response.html(Html.page(request, "Report",
                InfectiousDiseaseVitalSignReport.of(service.all()).toHtml(InfectiousDiseaseVitalSignViews.BASE)));
    }

    private Response print(Request request) {
        InfectiousDiseaseVitalSign row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(InfectiousDiseaseVitalSignViews.print(request, row));
    }

    private Response importForm(Request request) {
        return Response.html(InfectiousDiseaseVitalSignImporter.page(request, InfectiousDiseaseVitalSignViews.BASE, "", java.util.List.of()));
    }

    private Response importRows(Request request) {
        String csv = request.form("csv");
        InfectiousDiseaseVitalSignImporter.Result result = new InfectiousDiseaseVitalSignImporter(service).run(csv);
        if (!result.problems().isEmpty()) {
            return Response.html(422, InfectiousDiseaseVitalSignImporter.page(request, InfectiousDiseaseVitalSignViews.BASE, csv, result.problems()));
        }
        request.session().flash("Imported " + result.imported() + " row(s)");
        return Response.redirect(InfectiousDiseaseVitalSignViews.BASE);
    }

    private Response export(Request request) {
        return Response.csv("vitals.csv", service.exportCsv());
    }
}
