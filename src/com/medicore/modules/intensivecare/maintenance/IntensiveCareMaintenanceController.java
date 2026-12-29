package com.medicore.modules.intensivecare.maintenance;

import com.medicore.web.Html;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** HTTP routes for maintenance requests. */
public final class IntensiveCareMaintenanceController {
    private final IntensiveCareMaintenanceService service;

    public IntensiveCareMaintenanceController(Path dataDir) {
        service = new IntensiveCareMaintenanceService(dataDir);
    }

    public void register(Router router) {
        new IntensiveCareMaintenanceApi(service).register(router);
        String base = IntensiveCareMaintenanceViews.BASE;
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
        return Response.html(IntensiveCareMaintenanceViews.list(request, service.search(request.query(), request.page())));
    }

    private Response newForm(Request request) {
        return Response.html(IntensiveCareMaintenanceViews.form(request, 0, Map.of(), Map.of()));
    }

    private Response create(Request request) {
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, IntensiveCareMaintenanceViews.form(request, 0, values, errors));
        }
        IntensiveCareMaintenance row = service.create(values);
        request.session().flash("Entry saved");
        return Response.redirect(IntensiveCareMaintenanceViews.BASE + "/" + row.id());
    }

    private Response show(Request request) {
        IntensiveCareMaintenance row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(IntensiveCareMaintenanceViews.detail(request, row));
    }

    private Response editForm(Request request) {
        IntensiveCareMaintenance row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(IntensiveCareMaintenanceViews.form(request, row.id(), row.toForm(), Map.of()));
    }

    private Response update(Request request) {
        long id = request.id();
        service.find(id).orElseThrow(NotFoundException::new);
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, IntensiveCareMaintenanceViews.form(request, id, values, errors));
        }
        service.update(id, values).orElseThrow(NotFoundException::new);
        request.session().flash("Entry updated");
        return Response.redirect(IntensiveCareMaintenanceViews.BASE + "/" + id);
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
        return Response.redirect(IntensiveCareMaintenanceViews.BASE);
    }

    private Response report(Request request) {
        return Response.html(Html.page(request, "Report",
                IntensiveCareMaintenanceReport.of(service.all()).toHtml(IntensiveCareMaintenanceViews.BASE)));
    }

    private Response print(Request request) {
        IntensiveCareMaintenance row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(IntensiveCareMaintenanceViews.print(request, row));
    }

    private Response importForm(Request request) {
        return Response.html(IntensiveCareMaintenanceImporter.page(request, IntensiveCareMaintenanceViews.BASE, "", java.util.List.of()));
    }

    private Response importRows(Request request) {
        String csv = request.form("csv");
        IntensiveCareMaintenanceImporter.Result result = new IntensiveCareMaintenanceImporter(service).run(csv);
        if (!result.problems().isEmpty()) {
            return Response.html(422, IntensiveCareMaintenanceImporter.page(request, IntensiveCareMaintenanceViews.BASE, csv, result.problems()));
        }
        request.session().flash("Imported " + result.imported() + " row(s)");
        return Response.redirect(IntensiveCareMaintenanceViews.BASE);
    }

    private Response export(Request request) {
        return Response.csv("maintenance.csv", service.exportCsv());
    }
}
