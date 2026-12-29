package com.medicore.modules.neonatology.training;

import com.medicore.web.Html;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** HTTP routes for staff trainings. */
public final class NeonatologyTrainingController {
    private final NeonatologyTrainingService service;

    public NeonatologyTrainingController(Path dataDir) {
        service = new NeonatologyTrainingService(dataDir);
    }

    public void register(Router router) {
        new NeonatologyTrainingApi(service).register(router);
        String base = NeonatologyTrainingViews.BASE;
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
        return Response.html(NeonatologyTrainingViews.list(request, service.search(request.query(), request.page())));
    }

    private Response newForm(Request request) {
        return Response.html(NeonatologyTrainingViews.form(request, 0, Map.of(), Map.of()));
    }

    private Response create(Request request) {
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, NeonatologyTrainingViews.form(request, 0, values, errors));
        }
        NeonatologyTraining row = service.create(values);
        request.session().flash("Entry saved");
        return Response.redirect(NeonatologyTrainingViews.BASE + "/" + row.id());
    }

    private Response show(Request request) {
        NeonatologyTraining row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(NeonatologyTrainingViews.detail(request, row));
    }

    private Response editForm(Request request) {
        NeonatologyTraining row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(NeonatologyTrainingViews.form(request, row.id(), row.toForm(), Map.of()));
    }

    private Response update(Request request) {
        long id = request.id();
        service.find(id).orElseThrow(NotFoundException::new);
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, NeonatologyTrainingViews.form(request, id, values, errors));
        }
        service.update(id, values).orElseThrow(NotFoundException::new);
        request.session().flash("Entry updated");
        return Response.redirect(NeonatologyTrainingViews.BASE + "/" + id);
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
        return Response.redirect(NeonatologyTrainingViews.BASE);
    }

    private Response report(Request request) {
        return Response.html(Html.page(request, "Report",
                NeonatologyTrainingReport.of(service.all()).toHtml(NeonatologyTrainingViews.BASE)));
    }

    private Response print(Request request) {
        NeonatologyTraining row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(NeonatologyTrainingViews.print(request, row));
    }

    private Response importForm(Request request) {
        return Response.html(NeonatologyTrainingImporter.page(request, NeonatologyTrainingViews.BASE, "", java.util.List.of()));
    }

    private Response importRows(Request request) {
        String csv = request.form("csv");
        NeonatologyTrainingImporter.Result result = new NeonatologyTrainingImporter(service).run(csv);
        if (!result.problems().isEmpty()) {
            return Response.html(422, NeonatologyTrainingImporter.page(request, NeonatologyTrainingViews.BASE, csv, result.problems()));
        }
        request.session().flash("Imported " + result.imported() + " row(s)");
        return Response.redirect(NeonatologyTrainingViews.BASE);
    }

    private Response export(Request request) {
        return Response.csv("trainings.csv", service.exportCsv());
    }
}
