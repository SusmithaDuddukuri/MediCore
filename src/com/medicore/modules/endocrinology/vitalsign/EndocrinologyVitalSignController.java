package com.medicore.modules.endocrinology.vitalsign;

import com.medicore.web.Html;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** HTTP routes for vital signs. */
public final class EndocrinologyVitalSignController {
    private final EndocrinologyVitalSignService service;

    public EndocrinologyVitalSignController(Path dataDir) {
        service = new EndocrinologyVitalSignService(dataDir);
    }

    public void register(Router router) {
        new EndocrinologyVitalSignApi(service).register(router);
        String base = EndocrinologyVitalSignViews.BASE;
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
        return Response.html(EndocrinologyVitalSignViews.list(request, service.search(request.query(), request.page())));
    }

    private Response newForm(Request request) {
        return Response.html(EndocrinologyVitalSignViews.form(request, 0, Map.of(), Map.of()));
    }

    private Response create(Request request) {
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, EndocrinologyVitalSignViews.form(request, 0, values, errors));
        }
        EndocrinologyVitalSign row = service.create(values);
        request.session().flash("Entry saved");
        return Response.redirect(EndocrinologyVitalSignViews.BASE + "/" + row.id());
    }

    private Response show(Request request) {
        EndocrinologyVitalSign row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(EndocrinologyVitalSignViews.detail(request, row));
    }

    private Response editForm(Request request) {
        EndocrinologyVitalSign row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(EndocrinologyVitalSignViews.form(request, row.id(), row.toForm(), Map.of()));
    }

    private Response update(Request request) {
        long id = request.id();
        service.find(id).orElseThrow(NotFoundException::new);
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, EndocrinologyVitalSignViews.form(request, id, values, errors));
        }
        service.update(id, values).orElseThrow(NotFoundException::new);
        request.session().flash("Entry updated");
        return Response.redirect(EndocrinologyVitalSignViews.BASE + "/" + id);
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
        return Response.redirect(EndocrinologyVitalSignViews.BASE);
    }

    private Response report(Request request) {
        return Response.html(Html.page(request, "Report",
                EndocrinologyVitalSignReport.of(service.all()).toHtml(EndocrinologyVitalSignViews.BASE)));
    }

    private Response print(Request request) {
        EndocrinologyVitalSign row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(EndocrinologyVitalSignViews.print(request, row));
    }

    private Response importForm(Request request) {
        return Response.html(EndocrinologyVitalSignImporter.page(request, EndocrinologyVitalSignViews.BASE, "", java.util.List.of()));
    }

    private Response importRows(Request request) {
        String csv = request.form("csv");
        EndocrinologyVitalSignImporter.Result result = new EndocrinologyVitalSignImporter(service).run(csv);
        if (!result.problems().isEmpty()) {
            return Response.html(422, EndocrinologyVitalSignImporter.page(request, EndocrinologyVitalSignViews.BASE, csv, result.problems()));
        }
        request.session().flash("Imported " + result.imported() + " row(s)");
        return Response.redirect(EndocrinologyVitalSignViews.BASE);
    }

    private Response export(Request request) {
        return Response.csv("vitals.csv", service.exportCsv());
    }
}
