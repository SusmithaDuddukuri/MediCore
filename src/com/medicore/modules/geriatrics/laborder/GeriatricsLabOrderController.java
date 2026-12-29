package com.medicore.modules.geriatrics.laborder;

import com.medicore.web.Html;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** HTTP routes for lab orders. */
public final class GeriatricsLabOrderController {
    private final GeriatricsLabOrderService service;

    public GeriatricsLabOrderController(Path dataDir) {
        service = new GeriatricsLabOrderService(dataDir);
    }

    public void register(Router router) {
        new GeriatricsLabOrderApi(service).register(router);
        String base = GeriatricsLabOrderViews.BASE;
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
        return Response.html(GeriatricsLabOrderViews.list(request, service.search(request.query(), request.page())));
    }

    private Response newForm(Request request) {
        return Response.html(GeriatricsLabOrderViews.form(request, 0, Map.of(), Map.of()));
    }

    private Response create(Request request) {
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, GeriatricsLabOrderViews.form(request, 0, values, errors));
        }
        GeriatricsLabOrder row = service.create(values);
        request.session().flash("Entry saved");
        return Response.redirect(GeriatricsLabOrderViews.BASE + "/" + row.id());
    }

    private Response show(Request request) {
        GeriatricsLabOrder row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(GeriatricsLabOrderViews.detail(request, row));
    }

    private Response editForm(Request request) {
        GeriatricsLabOrder row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(GeriatricsLabOrderViews.form(request, row.id(), row.toForm(), Map.of()));
    }

    private Response update(Request request) {
        long id = request.id();
        service.find(id).orElseThrow(NotFoundException::new);
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, GeriatricsLabOrderViews.form(request, id, values, errors));
        }
        service.update(id, values).orElseThrow(NotFoundException::new);
        request.session().flash("Entry updated");
        return Response.redirect(GeriatricsLabOrderViews.BASE + "/" + id);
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
        return Response.redirect(GeriatricsLabOrderViews.BASE);
    }

    private Response report(Request request) {
        return Response.html(Html.page(request, "Report",
                GeriatricsLabOrderReport.of(service.all()).toHtml(GeriatricsLabOrderViews.BASE)));
    }

    private Response print(Request request) {
        GeriatricsLabOrder row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(GeriatricsLabOrderViews.print(request, row));
    }

    private Response importForm(Request request) {
        return Response.html(GeriatricsLabOrderImporter.page(request, GeriatricsLabOrderViews.BASE, "", java.util.List.of()));
    }

    private Response importRows(Request request) {
        String csv = request.form("csv");
        GeriatricsLabOrderImporter.Result result = new GeriatricsLabOrderImporter(service).run(csv);
        if (!result.problems().isEmpty()) {
            return Response.html(422, GeriatricsLabOrderImporter.page(request, GeriatricsLabOrderViews.BASE, csv, result.problems()));
        }
        request.session().flash("Imported " + result.imported() + " row(s)");
        return Response.redirect(GeriatricsLabOrderViews.BASE);
    }

    private Response export(Request request) {
        return Response.csv("lab-orders.csv", service.exportCsv());
    }
}
