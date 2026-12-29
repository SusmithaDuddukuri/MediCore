package com.medicore.modules.neurosurgery.incident;

import com.medicore.web.Html;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** HTTP routes for incident reports. */
public final class NeurosurgeryIncidentController {
    private final NeurosurgeryIncidentService service;

    public NeurosurgeryIncidentController(Path dataDir) {
        service = new NeurosurgeryIncidentService(dataDir);
    }

    public void register(Router router) {
        new NeurosurgeryIncidentApi(service).register(router);
        String base = NeurosurgeryIncidentViews.BASE;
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
        return Response.html(NeurosurgeryIncidentViews.list(request, service.search(request.query(), request.page())));
    }

    private Response newForm(Request request) {
        return Response.html(NeurosurgeryIncidentViews.form(request, 0, Map.of(), Map.of()));
    }

    private Response create(Request request) {
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, NeurosurgeryIncidentViews.form(request, 0, values, errors));
        }
        NeurosurgeryIncident row = service.create(values);
        request.session().flash("Entry saved");
        return Response.redirect(NeurosurgeryIncidentViews.BASE + "/" + row.id());
    }

    private Response show(Request request) {
        NeurosurgeryIncident row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(NeurosurgeryIncidentViews.detail(request, row));
    }

    private Response editForm(Request request) {
        NeurosurgeryIncident row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(NeurosurgeryIncidentViews.form(request, row.id(), row.toForm(), Map.of()));
    }

    private Response update(Request request) {
        long id = request.id();
        service.find(id).orElseThrow(NotFoundException::new);
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, NeurosurgeryIncidentViews.form(request, id, values, errors));
        }
        service.update(id, values).orElseThrow(NotFoundException::new);
        request.session().flash("Entry updated");
        return Response.redirect(NeurosurgeryIncidentViews.BASE + "/" + id);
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
        return Response.redirect(NeurosurgeryIncidentViews.BASE);
    }

    private Response report(Request request) {
        return Response.html(Html.page(request, "Report",
                NeurosurgeryIncidentReport.of(service.all()).toHtml(NeurosurgeryIncidentViews.BASE)));
    }

    private Response print(Request request) {
        NeurosurgeryIncident row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(NeurosurgeryIncidentViews.print(request, row));
    }

    private Response importForm(Request request) {
        return Response.html(NeurosurgeryIncidentImporter.page(request, NeurosurgeryIncidentViews.BASE, "", java.util.List.of()));
    }

    private Response importRows(Request request) {
        String csv = request.form("csv");
        NeurosurgeryIncidentImporter.Result result = new NeurosurgeryIncidentImporter(service).run(csv);
        if (!result.problems().isEmpty()) {
            return Response.html(422, NeurosurgeryIncidentImporter.page(request, NeurosurgeryIncidentViews.BASE, csv, result.problems()));
        }
        request.session().flash("Imported " + result.imported() + " row(s)");
        return Response.redirect(NeurosurgeryIncidentViews.BASE);
    }

    private Response export(Request request) {
        return Response.csv("incidents.csv", service.exportCsv());
    }
}
