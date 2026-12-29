package com.medicore.modules.vascularsurgery.laborder;

import com.medicore.web.Html;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** HTTP routes for lab orders. */
public final class VascularSurgeryLabOrderController {
    private final VascularSurgeryLabOrderService service;

    public VascularSurgeryLabOrderController(Path dataDir) {
        service = new VascularSurgeryLabOrderService(dataDir);
    }

    public void register(Router router) {
        new VascularSurgeryLabOrderApi(service).register(router);
        String base = VascularSurgeryLabOrderViews.BASE;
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
        return Response.html(VascularSurgeryLabOrderViews.list(request, service.search(request.query(), request.page())));
    }

    private Response newForm(Request request) {
        return Response.html(VascularSurgeryLabOrderViews.form(request, 0, Map.of(), Map.of()));
    }

    private Response create(Request request) {
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, VascularSurgeryLabOrderViews.form(request, 0, values, errors));
        }
        VascularSurgeryLabOrder row = service.create(values);
        request.session().flash("Entry saved");
        return Response.redirect(VascularSurgeryLabOrderViews.BASE + "/" + row.id());
    }

    private Response show(Request request) {
        VascularSurgeryLabOrder row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(VascularSurgeryLabOrderViews.detail(request, row));
    }

    private Response editForm(Request request) {
        VascularSurgeryLabOrder row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(VascularSurgeryLabOrderViews.form(request, row.id(), row.toForm(), Map.of()));
    }

    private Response update(Request request) {
        long id = request.id();
        service.find(id).orElseThrow(NotFoundException::new);
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, VascularSurgeryLabOrderViews.form(request, id, values, errors));
        }
        service.update(id, values).orElseThrow(NotFoundException::new);
        request.session().flash("Entry updated");
        return Response.redirect(VascularSurgeryLabOrderViews.BASE + "/" + id);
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
        return Response.redirect(VascularSurgeryLabOrderViews.BASE);
    }

    private Response report(Request request) {
        return Response.html(Html.page(request, "Report",
                VascularSurgeryLabOrderReport.of(service.all()).toHtml(VascularSurgeryLabOrderViews.BASE)));
    }

    private Response print(Request request) {
        VascularSurgeryLabOrder row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(VascularSurgeryLabOrderViews.print(request, row));
    }

    private Response importForm(Request request) {
        return Response.html(VascularSurgeryLabOrderImporter.page(request, VascularSurgeryLabOrderViews.BASE, "", java.util.List.of()));
    }

    private Response importRows(Request request) {
        String csv = request.form("csv");
        VascularSurgeryLabOrderImporter.Result result = new VascularSurgeryLabOrderImporter(service).run(csv);
        if (!result.problems().isEmpty()) {
            return Response.html(422, VascularSurgeryLabOrderImporter.page(request, VascularSurgeryLabOrderViews.BASE, csv, result.problems()));
        }
        request.session().flash("Imported " + result.imported() + " row(s)");
        return Response.redirect(VascularSurgeryLabOrderViews.BASE);
    }

    private Response export(Request request) {
        return Response.csv("lab-orders.csv", service.exportCsv());
    }
}
