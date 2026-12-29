package com.medicore.modules.cardiology.stock;

import com.medicore.web.Html;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** HTTP routes for inventory. */
public final class CardiologyStockController {
    private final CardiologyStockService service;

    public CardiologyStockController(Path dataDir) {
        service = new CardiologyStockService(dataDir);
    }

    public void register(Router router) {
        new CardiologyStockApi(service).register(router);
        String base = CardiologyStockViews.BASE;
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
        return Response.html(CardiologyStockViews.list(request, service.search(request.query(), request.page())));
    }

    private Response newForm(Request request) {
        return Response.html(CardiologyStockViews.form(request, 0, Map.of(), Map.of()));
    }

    private Response create(Request request) {
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, CardiologyStockViews.form(request, 0, values, errors));
        }
        CardiologyStock row = service.create(values);
        request.session().flash("Entry saved");
        return Response.redirect(CardiologyStockViews.BASE + "/" + row.id());
    }

    private Response show(Request request) {
        CardiologyStock row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(CardiologyStockViews.detail(request, row));
    }

    private Response editForm(Request request) {
        CardiologyStock row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(CardiologyStockViews.form(request, row.id(), row.toForm(), Map.of()));
    }

    private Response update(Request request) {
        long id = request.id();
        service.find(id).orElseThrow(NotFoundException::new);
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, CardiologyStockViews.form(request, id, values, errors));
        }
        service.update(id, values).orElseThrow(NotFoundException::new);
        request.session().flash("Entry updated");
        return Response.redirect(CardiologyStockViews.BASE + "/" + id);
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
        return Response.redirect(CardiologyStockViews.BASE);
    }

    private Response report(Request request) {
        return Response.html(Html.page(request, "Report",
                CardiologyStockReport.of(service.all()).toHtml(CardiologyStockViews.BASE)));
    }

    private Response print(Request request) {
        CardiologyStock row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(CardiologyStockViews.print(request, row));
    }

    private Response importForm(Request request) {
        return Response.html(CardiologyStockImporter.page(request, CardiologyStockViews.BASE, "", java.util.List.of()));
    }

    private Response importRows(Request request) {
        String csv = request.form("csv");
        CardiologyStockImporter.Result result = new CardiologyStockImporter(service).run(csv);
        if (!result.problems().isEmpty()) {
            return Response.html(422, CardiologyStockImporter.page(request, CardiologyStockViews.BASE, csv, result.problems()));
        }
        request.session().flash("Imported " + result.imported() + " row(s)");
        return Response.redirect(CardiologyStockViews.BASE);
    }

    private Response export(Request request) {
        return Response.csv("inventory.csv", service.exportCsv());
    }
}
