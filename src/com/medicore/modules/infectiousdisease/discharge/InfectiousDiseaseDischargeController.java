package com.medicore.modules.infectiousdisease.discharge;

import com.medicore.web.Html;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** HTTP routes for discharges. */
public final class InfectiousDiseaseDischargeController {
    private final InfectiousDiseaseDischargeService service;

    public InfectiousDiseaseDischargeController(Path dataDir) {
        service = new InfectiousDiseaseDischargeService(dataDir);
    }

    public void register(Router router) {
        new InfectiousDiseaseDischargeApi(service).register(router);
        String base = InfectiousDiseaseDischargeViews.BASE;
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
        return Response.html(InfectiousDiseaseDischargeViews.list(request, service.search(request.query(), request.page())));
    }

    private Response newForm(Request request) {
        return Response.html(InfectiousDiseaseDischargeViews.form(request, 0, Map.of(), Map.of()));
    }

    private Response create(Request request) {
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, InfectiousDiseaseDischargeViews.form(request, 0, values, errors));
        }
        InfectiousDiseaseDischarge row = service.create(values);
        request.session().flash("Entry saved");
        return Response.redirect(InfectiousDiseaseDischargeViews.BASE + "/" + row.id());
    }

    private Response show(Request request) {
        InfectiousDiseaseDischarge row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(InfectiousDiseaseDischargeViews.detail(request, row));
    }

    private Response editForm(Request request) {
        InfectiousDiseaseDischarge row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(InfectiousDiseaseDischargeViews.form(request, row.id(), row.toForm(), Map.of()));
    }

    private Response update(Request request) {
        long id = request.id();
        service.find(id).orElseThrow(NotFoundException::new);
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, InfectiousDiseaseDischargeViews.form(request, id, values, errors));
        }
        service.update(id, values).orElseThrow(NotFoundException::new);
        request.session().flash("Entry updated");
        return Response.redirect(InfectiousDiseaseDischargeViews.BASE + "/" + id);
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
        return Response.redirect(InfectiousDiseaseDischargeViews.BASE);
    }

    private Response report(Request request) {
        return Response.html(Html.page(request, "Report",
                InfectiousDiseaseDischargeReport.of(service.all()).toHtml(InfectiousDiseaseDischargeViews.BASE)));
    }

    private Response print(Request request) {
        InfectiousDiseaseDischarge row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(InfectiousDiseaseDischargeViews.print(request, row));
    }

    private Response importForm(Request request) {
        return Response.html(InfectiousDiseaseDischargeImporter.page(request, InfectiousDiseaseDischargeViews.BASE, "", java.util.List.of()));
    }

    private Response importRows(Request request) {
        String csv = request.form("csv");
        InfectiousDiseaseDischargeImporter.Result result = new InfectiousDiseaseDischargeImporter(service).run(csv);
        if (!result.problems().isEmpty()) {
            return Response.html(422, InfectiousDiseaseDischargeImporter.page(request, InfectiousDiseaseDischargeViews.BASE, csv, result.problems()));
        }
        request.session().flash("Imported " + result.imported() + " row(s)");
        return Response.redirect(InfectiousDiseaseDischargeViews.BASE);
    }

    private Response export(Request request) {
        return Response.csv("discharges.csv", service.exportCsv());
    }
}
