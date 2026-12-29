package com.medicore.modules.infectiousdisease.followup;

import com.medicore.web.Html;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** HTTP routes for follow-ups. */
public final class InfectiousDiseaseFollowUpController {
    private final InfectiousDiseaseFollowUpService service;

    public InfectiousDiseaseFollowUpController(Path dataDir) {
        service = new InfectiousDiseaseFollowUpService(dataDir);
    }

    public void register(Router router) {
        new InfectiousDiseaseFollowUpApi(service).register(router);
        String base = InfectiousDiseaseFollowUpViews.BASE;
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
        return Response.html(InfectiousDiseaseFollowUpViews.list(request, service.search(request.query(), request.page())));
    }

    private Response newForm(Request request) {
        return Response.html(InfectiousDiseaseFollowUpViews.form(request, 0, Map.of(), Map.of()));
    }

    private Response create(Request request) {
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, InfectiousDiseaseFollowUpViews.form(request, 0, values, errors));
        }
        InfectiousDiseaseFollowUp row = service.create(values);
        request.session().flash("Entry saved");
        return Response.redirect(InfectiousDiseaseFollowUpViews.BASE + "/" + row.id());
    }

    private Response show(Request request) {
        InfectiousDiseaseFollowUp row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(InfectiousDiseaseFollowUpViews.detail(request, row));
    }

    private Response editForm(Request request) {
        InfectiousDiseaseFollowUp row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(InfectiousDiseaseFollowUpViews.form(request, row.id(), row.toForm(), Map.of()));
    }

    private Response update(Request request) {
        long id = request.id();
        service.find(id).orElseThrow(NotFoundException::new);
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, InfectiousDiseaseFollowUpViews.form(request, id, values, errors));
        }
        service.update(id, values).orElseThrow(NotFoundException::new);
        request.session().flash("Entry updated");
        return Response.redirect(InfectiousDiseaseFollowUpViews.BASE + "/" + id);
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
        return Response.redirect(InfectiousDiseaseFollowUpViews.BASE);
    }

    private Response report(Request request) {
        return Response.html(Html.page(request, "Report",
                InfectiousDiseaseFollowUpReport.of(service.all()).toHtml(InfectiousDiseaseFollowUpViews.BASE)));
    }

    private Response print(Request request) {
        InfectiousDiseaseFollowUp row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(InfectiousDiseaseFollowUpViews.print(request, row));
    }

    private Response importForm(Request request) {
        return Response.html(InfectiousDiseaseFollowUpImporter.page(request, InfectiousDiseaseFollowUpViews.BASE, "", java.util.List.of()));
    }

    private Response importRows(Request request) {
        String csv = request.form("csv");
        InfectiousDiseaseFollowUpImporter.Result result = new InfectiousDiseaseFollowUpImporter(service).run(csv);
        if (!result.problems().isEmpty()) {
            return Response.html(422, InfectiousDiseaseFollowUpImporter.page(request, InfectiousDiseaseFollowUpViews.BASE, csv, result.problems()));
        }
        request.session().flash("Imported " + result.imported() + " row(s)");
        return Response.redirect(InfectiousDiseaseFollowUpViews.BASE);
    }

    private Response export(Request request) {
        return Response.csv("follow-ups.csv", service.exportCsv());
    }
}
