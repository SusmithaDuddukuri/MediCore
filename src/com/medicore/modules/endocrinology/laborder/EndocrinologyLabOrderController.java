package com.medicore.modules.endocrinology.laborder;

import com.medicore.web.Html;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** HTTP routes for lab orders. */
public final class EndocrinologyLabOrderController {
    private final EndocrinologyLabOrderService service;

    public EndocrinologyLabOrderController(Path dataDir) {
        service = new EndocrinologyLabOrderService(dataDir);
    }

    public void register(Router router) {
        new EndocrinologyLabOrderApi(service).register(router);
        String base = EndocrinologyLabOrderViews.BASE;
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
        return Response.html(EndocrinologyLabOrderViews.list(request, service.search(request.query(), request.page())));
    }

    private Response newForm(Request request) {
        return Response.html(EndocrinologyLabOrderViews.form(request, 0, Map.of(), Map.of()));
    }

    private Response create(Request request) {
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, EndocrinologyLabOrderViews.form(request, 0, values, errors));
        }
        EndocrinologyLabOrder row = service.create(values);
        request.session().flash("Entry saved");
        return Response.redirect(EndocrinologyLabOrderViews.BASE + "/" + row.id());
    }

    private Response show(Request request) {
        EndocrinologyLabOrder row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(EndocrinologyLabOrderViews.detail(request, row));
    }

    private Response editForm(Request request) {
        EndocrinologyLabOrder row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(EndocrinologyLabOrderViews.form(request, row.id(), row.toForm(), Map.of()));
    }

    private Response update(Request request) {
        long id = request.id();
        service.find(id).orElseThrow(NotFoundException::new);
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, EndocrinologyLabOrderViews.form(request, id, values, errors));
        }
        service.update(id, values).orElseThrow(NotFoundException::new);
        request.session().flash("Entry updated");
        return Response.redirect(EndocrinologyLabOrderViews.BASE + "/" + id);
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
        return Response.redirect(EndocrinologyLabOrderViews.BASE);
    }

    private Response report(Request request) {
        return Response.html(Html.page(request, "Report",
                EndocrinologyLabOrderReport.of(service.all()).toHtml(EndocrinologyLabOrderViews.BASE)));
    }

    private Response print(Request request) {
        EndocrinologyLabOrder row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(EndocrinologyLabOrderViews.print(request, row));
    }

    private Response importForm(Request request) {
        return Response.html(EndocrinologyLabOrderImporter.page(request, EndocrinologyLabOrderViews.BASE, "", java.util.List.of()));
    }

    private Response importRows(Request request) {
        String csv = request.form("csv");
        EndocrinologyLabOrderImporter.Result result = new EndocrinologyLabOrderImporter(service).run(csv);
        if (!result.problems().isEmpty()) {
            return Response.html(422, EndocrinologyLabOrderImporter.page(request, EndocrinologyLabOrderViews.BASE, csv, result.problems()));
        }
        request.session().flash("Imported " + result.imported() + " row(s)");
        return Response.redirect(EndocrinologyLabOrderViews.BASE);
    }

    private Response export(Request request) {
        return Response.csv("lab-orders.csv", service.exportCsv());
    }
}
