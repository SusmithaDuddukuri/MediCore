package com.medicore.modules.hematology.admission;

import com.medicore.web.Html;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** HTTP routes for admissions. */
public final class HematologyAdmissionController {
    private final HematologyAdmissionService service;

    public HematologyAdmissionController(Path dataDir) {
        service = new HematologyAdmissionService(dataDir);
    }

    public void register(Router router) {
        new HematologyAdmissionApi(service).register(router);
        String base = HematologyAdmissionViews.BASE;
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
        return Response.html(HematologyAdmissionViews.list(request, service.search(request.query(), request.page())));
    }

    private Response newForm(Request request) {
        return Response.html(HematologyAdmissionViews.form(request, 0, Map.of(), Map.of()));
    }

    private Response create(Request request) {
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, HematologyAdmissionViews.form(request, 0, values, errors));
        }
        HematologyAdmission row = service.create(values);
        request.session().flash("Entry saved");
        return Response.redirect(HematologyAdmissionViews.BASE + "/" + row.id());
    }

    private Response show(Request request) {
        HematologyAdmission row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(HematologyAdmissionViews.detail(request, row));
    }

    private Response editForm(Request request) {
        HematologyAdmission row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(HematologyAdmissionViews.form(request, row.id(), row.toForm(), Map.of()));
    }

    private Response update(Request request) {
        long id = request.id();
        service.find(id).orElseThrow(NotFoundException::new);
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, HematologyAdmissionViews.form(request, id, values, errors));
        }
        service.update(id, values).orElseThrow(NotFoundException::new);
        request.session().flash("Entry updated");
        return Response.redirect(HematologyAdmissionViews.BASE + "/" + id);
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
        return Response.redirect(HematologyAdmissionViews.BASE);
    }

    private Response report(Request request) {
        return Response.html(Html.page(request, "Report",
                HematologyAdmissionReport.of(service.all()).toHtml(HematologyAdmissionViews.BASE)));
    }

    private Response print(Request request) {
        HematologyAdmission row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(HematologyAdmissionViews.print(request, row));
    }

    private Response importForm(Request request) {
        return Response.html(HematologyAdmissionImporter.page(request, HematologyAdmissionViews.BASE, "", java.util.List.of()));
    }

    private Response importRows(Request request) {
        String csv = request.form("csv");
        HematologyAdmissionImporter.Result result = new HematologyAdmissionImporter(service).run(csv);
        if (!result.problems().isEmpty()) {
            return Response.html(422, HematologyAdmissionImporter.page(request, HematologyAdmissionViews.BASE, csv, result.problems()));
        }
        request.session().flash("Imported " + result.imported() + " row(s)");
        return Response.redirect(HematologyAdmissionViews.BASE);
    }

    private Response export(Request request) {
        return Response.csv("admissions.csv", service.exportCsv());
    }
}
