package com.medicore.modules.anesthesiology.prescription;

import com.medicore.web.Html;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** HTTP routes for prescriptions. */
public final class AnesthesiologyPrescriptionController {
    private final AnesthesiologyPrescriptionService service;

    public AnesthesiologyPrescriptionController(Path dataDir) {
        service = new AnesthesiologyPrescriptionService(dataDir);
    }

    public void register(Router router) {
        new AnesthesiologyPrescriptionApi(service).register(router);
        String base = AnesthesiologyPrescriptionViews.BASE;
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
        return Response.html(AnesthesiologyPrescriptionViews.list(request, service.search(request.query(), request.page())));
    }

    private Response newForm(Request request) {
        return Response.html(AnesthesiologyPrescriptionViews.form(request, 0, Map.of(), Map.of()));
    }

    private Response create(Request request) {
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, AnesthesiologyPrescriptionViews.form(request, 0, values, errors));
        }
        AnesthesiologyPrescription row = service.create(values);
        request.session().flash("Entry saved");
        return Response.redirect(AnesthesiologyPrescriptionViews.BASE + "/" + row.id());
    }

    private Response show(Request request) {
        AnesthesiologyPrescription row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(AnesthesiologyPrescriptionViews.detail(request, row));
    }

    private Response editForm(Request request) {
        AnesthesiologyPrescription row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(AnesthesiologyPrescriptionViews.form(request, row.id(), row.toForm(), Map.of()));
    }

    private Response update(Request request) {
        long id = request.id();
        service.find(id).orElseThrow(NotFoundException::new);
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, AnesthesiologyPrescriptionViews.form(request, id, values, errors));
        }
        service.update(id, values).orElseThrow(NotFoundException::new);
        request.session().flash("Entry updated");
        return Response.redirect(AnesthesiologyPrescriptionViews.BASE + "/" + id);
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
        return Response.redirect(AnesthesiologyPrescriptionViews.BASE);
    }

    private Response report(Request request) {
        return Response.html(Html.page(request, "Report",
                AnesthesiologyPrescriptionReport.of(service.all()).toHtml(AnesthesiologyPrescriptionViews.BASE)));
    }

    private Response print(Request request) {
        AnesthesiologyPrescription row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(AnesthesiologyPrescriptionViews.print(request, row));
    }

    private Response importForm(Request request) {
        return Response.html(AnesthesiologyPrescriptionImporter.page(request, AnesthesiologyPrescriptionViews.BASE, "", java.util.List.of()));
    }

    private Response importRows(Request request) {
        String csv = request.form("csv");
        AnesthesiologyPrescriptionImporter.Result result = new AnesthesiologyPrescriptionImporter(service).run(csv);
        if (!result.problems().isEmpty()) {
            return Response.html(422, AnesthesiologyPrescriptionImporter.page(request, AnesthesiologyPrescriptionViews.BASE, csv, result.problems()));
        }
        request.session().flash("Imported " + result.imported() + " row(s)");
        return Response.redirect(AnesthesiologyPrescriptionViews.BASE);
    }

    private Response export(Request request) {
        return Response.csv("prescriptions.csv", service.exportCsv());
    }
}
