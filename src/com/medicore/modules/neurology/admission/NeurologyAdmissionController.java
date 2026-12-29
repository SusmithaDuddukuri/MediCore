package com.medicore.modules.neurology.admission;

import com.medicore.web.Html;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** HTTP routes for admissions. */
public final class NeurologyAdmissionController {
    private final NeurologyAdmissionService service;

    public NeurologyAdmissionController(Path dataDir) {
        service = new NeurologyAdmissionService(dataDir);
    }

    public void register(Router router) {
        new NeurologyAdmissionApi(service).register(router);
        String base = NeurologyAdmissionViews.BASE;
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
        return Response.html(NeurologyAdmissionViews.list(request, service.search(request.query(), request.page())));
    }

    private Response newForm(Request request) {
        return Response.html(NeurologyAdmissionViews.form(request, 0, Map.of(), Map.of()));
    }

    private Response create(Request request) {
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, NeurologyAdmissionViews.form(request, 0, values, errors));
        }
        NeurologyAdmission row = service.create(values);
        request.session().flash("Entry saved");
        return Response.redirect(NeurologyAdmissionViews.BASE + "/" + row.id());
    }

    private Response show(Request request) {
        NeurologyAdmission row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(NeurologyAdmissionViews.detail(request, row));
    }

    private Response editForm(Request request) {
        NeurologyAdmission row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(NeurologyAdmissionViews.form(request, row.id(), row.toForm(), Map.of()));
    }

    private Response update(Request request) {
        long id = request.id();
        service.find(id).orElseThrow(NotFoundException::new);
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, NeurologyAdmissionViews.form(request, id, values, errors));
        }
        service.update(id, values).orElseThrow(NotFoundException::new);
        request.session().flash("Entry updated");
        return Response.redirect(NeurologyAdmissionViews.BASE + "/" + id);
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
        return Response.redirect(NeurologyAdmissionViews.BASE);
    }

    private Response report(Request request) {
        return Response.html(Html.page(request, "Report",
                NeurologyAdmissionReport.of(service.all()).toHtml(NeurologyAdmissionViews.BASE)));
    }

    private Response print(Request request) {
        NeurologyAdmission row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(NeurologyAdmissionViews.print(request, row));
    }

    private Response importForm(Request request) {
        return Response.html(NeurologyAdmissionImporter.page(request, NeurologyAdmissionViews.BASE, "", java.util.List.of()));
    }

    private Response importRows(Request request) {
        String csv = request.form("csv");
        NeurologyAdmissionImporter.Result result = new NeurologyAdmissionImporter(service).run(csv);
        if (!result.problems().isEmpty()) {
            return Response.html(422, NeurologyAdmissionImporter.page(request, NeurologyAdmissionViews.BASE, csv, result.problems()));
        }
        request.session().flash("Imported " + result.imported() + " row(s)");
        return Response.redirect(NeurologyAdmissionViews.BASE);
    }

    private Response export(Request request) {
        return Response.csv("admissions.csv", service.exportCsv());
    }
}
