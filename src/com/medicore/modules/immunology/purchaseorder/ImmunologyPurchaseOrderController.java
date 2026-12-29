package com.medicore.modules.immunology.purchaseorder;

import com.medicore.web.Html;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** HTTP routes for purchase orders. */
public final class ImmunologyPurchaseOrderController {
    private final ImmunologyPurchaseOrderService service;

    public ImmunologyPurchaseOrderController(Path dataDir) {
        service = new ImmunologyPurchaseOrderService(dataDir);
    }

    public void register(Router router) {
        new ImmunologyPurchaseOrderApi(service).register(router);
        String base = ImmunologyPurchaseOrderViews.BASE;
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
        return Response.html(ImmunologyPurchaseOrderViews.list(request, service.search(request.query(), request.page())));
    }

    private Response newForm(Request request) {
        return Response.html(ImmunologyPurchaseOrderViews.form(request, 0, Map.of(), Map.of()));
    }

    private Response create(Request request) {
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, ImmunologyPurchaseOrderViews.form(request, 0, values, errors));
        }
        ImmunologyPurchaseOrder row = service.create(values);
        request.session().flash("Entry saved");
        return Response.redirect(ImmunologyPurchaseOrderViews.BASE + "/" + row.id());
    }

    private Response show(Request request) {
        ImmunologyPurchaseOrder row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(ImmunologyPurchaseOrderViews.detail(request, row));
    }

    private Response editForm(Request request) {
        ImmunologyPurchaseOrder row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(ImmunologyPurchaseOrderViews.form(request, row.id(), row.toForm(), Map.of()));
    }

    private Response update(Request request) {
        long id = request.id();
        service.find(id).orElseThrow(NotFoundException::new);
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, ImmunologyPurchaseOrderViews.form(request, id, values, errors));
        }
        service.update(id, values).orElseThrow(NotFoundException::new);
        request.session().flash("Entry updated");
        return Response.redirect(ImmunologyPurchaseOrderViews.BASE + "/" + id);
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
        return Response.redirect(ImmunologyPurchaseOrderViews.BASE);
    }

    private Response report(Request request) {
        return Response.html(Html.page(request, "Report",
                ImmunologyPurchaseOrderReport.of(service.all()).toHtml(ImmunologyPurchaseOrderViews.BASE)));
    }

    private Response print(Request request) {
        ImmunologyPurchaseOrder row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(ImmunologyPurchaseOrderViews.print(request, row));
    }

    private Response importForm(Request request) {
        return Response.html(ImmunologyPurchaseOrderImporter.page(request, ImmunologyPurchaseOrderViews.BASE, "", java.util.List.of()));
    }

    private Response importRows(Request request) {
        String csv = request.form("csv");
        ImmunologyPurchaseOrderImporter.Result result = new ImmunologyPurchaseOrderImporter(service).run(csv);
        if (!result.problems().isEmpty()) {
            return Response.html(422, ImmunologyPurchaseOrderImporter.page(request, ImmunologyPurchaseOrderViews.BASE, csv, result.problems()));
        }
        request.session().flash("Imported " + result.imported() + " row(s)");
        return Response.redirect(ImmunologyPurchaseOrderViews.BASE);
    }

    private Response export(Request request) {
        return Response.csv("purchases.csv", service.exportCsv());
    }
}
