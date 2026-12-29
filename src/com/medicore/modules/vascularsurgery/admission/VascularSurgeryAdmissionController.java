package com.medicore.modules.vascularsurgery.admission;

import com.medicore.web.Html;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** HTTP routes for admissions. */
public final class VascularSurgeryAdmissionController {
    private final VascularSurgeryAdmissionService service;

    public VascularSurgeryAdmissionController(Path dataDir) {
        service = new VascularSurgeryAdmissionService(dataDir);
    }

    public void register(Router router) {
        new VascularSurgeryAdmissionApi(service).register(router);
        String base = VascularSurgeryAdmissionViews.BASE;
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
        return Response.html(VascularSurgeryAdmissionViews.list(request, service.search(request.query(), request.page())));
    }

    private Response newForm(Request request) {
        return Response.html(VascularSurgeryAdmissionViews.form(request, 0, Map.of(), Map.of()));
    }

    private Response create(Request request) {
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, VascularSurgeryAdmissionViews.form(request, 0, values, errors));
        }
        VascularSurgeryAdmission row = service.create(values);
        request.session().flash("Entry saved");
        return Response.redirect(VascularSurgeryAdmissionViews.BASE + "/" + row.id());
    }

    private Response show(Request request) {
        VascularSurgeryAdmission row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(VascularSurgeryAdmissionViews.detail(request, row));
    }

    private Response editForm(Request request) {
        VascularSurgeryAdmission row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(VascularSurgeryAdmissionViews.form(request, row.id(), row.toForm(), Map.of()));
    }

    private Response update(Request request) {
        long id = request.id();
        service.find(id).orElseThrow(NotFoundException::new);
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, VascularSurgeryAdmissionViews.form(request, id, values, errors));
        }
        service.update(id, values).orElseThrow(NotFoundException::new);
        request.session().flash("Entry updated");
        return Response.redirect(VascularSurgeryAdmissionViews.BASE + "/" + id);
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
        return Response.redirect(VascularSurgeryAdmissionViews.BASE);
    }

    private Response report(Request request) {
        return Response.html(Html.page(request, "Report",
                VascularSurgeryAdmissionReport.of(service.all()).toHtml(VascularSurgeryAdmissionViews.BASE)));
    }

    private Response print(Request request) {
        VascularSurgeryAdmission row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(VascularSurgeryAdmissionViews.print(request, row));
    }

    private Response importForm(Request request) {
        return Response.html(VascularSurgeryAdmissionImporter.page(request, VascularSurgeryAdmissionViews.BASE, "", java.util.List.of()));
    }

    private Response importRows(Request request) {
        String csv = request.form("csv");
        VascularSurgeryAdmissionImporter.Result result = new VascularSurgeryAdmissionImporter(service).run(csv);
        if (!result.problems().isEmpty()) {
            return Response.html(422, VascularSurgeryAdmissionImporter.page(request, VascularSurgeryAdmissionViews.BASE, csv, result.problems()));
        }
        request.session().flash("Imported " + result.imported() + " row(s)");
        return Response.redirect(VascularSurgeryAdmissionViews.BASE);
    }

    private Response export(Request request) {
        return Response.csv("admissions.csv", service.exportCsv());
    }
}
