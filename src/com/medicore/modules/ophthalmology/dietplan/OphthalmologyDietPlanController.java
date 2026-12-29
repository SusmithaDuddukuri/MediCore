package com.medicore.modules.ophthalmology.dietplan;

import com.medicore.web.Html;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** HTTP routes for diet plans. */
public final class OphthalmologyDietPlanController {
    private final OphthalmologyDietPlanService service;

    public OphthalmologyDietPlanController(Path dataDir) {
        service = new OphthalmologyDietPlanService(dataDir);
    }

    public void register(Router router) {
        new OphthalmologyDietPlanApi(service).register(router);
        String base = OphthalmologyDietPlanViews.BASE;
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
        return Response.html(OphthalmologyDietPlanViews.list(request, service.search(request.query(), request.page())));
    }

    private Response newForm(Request request) {
        return Response.html(OphthalmologyDietPlanViews.form(request, 0, Map.of(), Map.of()));
    }

    private Response create(Request request) {
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, OphthalmologyDietPlanViews.form(request, 0, values, errors));
        }
        OphthalmologyDietPlan row = service.create(values);
        request.session().flash("Entry saved");
        return Response.redirect(OphthalmologyDietPlanViews.BASE + "/" + row.id());
    }

    private Response show(Request request) {
        OphthalmologyDietPlan row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(OphthalmologyDietPlanViews.detail(request, row));
    }

    private Response editForm(Request request) {
        OphthalmologyDietPlan row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(OphthalmologyDietPlanViews.form(request, row.id(), row.toForm(), Map.of()));
    }

    private Response update(Request request) {
        long id = request.id();
        service.find(id).orElseThrow(NotFoundException::new);
        Map<String, String> values = new LinkedHashMap<>(request.form());
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) {
            return Response.html(422, OphthalmologyDietPlanViews.form(request, id, values, errors));
        }
        service.update(id, values).orElseThrow(NotFoundException::new);
        request.session().flash("Entry updated");
        return Response.redirect(OphthalmologyDietPlanViews.BASE + "/" + id);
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
        return Response.redirect(OphthalmologyDietPlanViews.BASE);
    }

    private Response report(Request request) {
        return Response.html(Html.page(request, "Report",
                OphthalmologyDietPlanReport.of(service.all()).toHtml(OphthalmologyDietPlanViews.BASE)));
    }

    private Response print(Request request) {
        OphthalmologyDietPlan row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.html(OphthalmologyDietPlanViews.print(request, row));
    }

    private Response importForm(Request request) {
        return Response.html(OphthalmologyDietPlanImporter.page(request, OphthalmologyDietPlanViews.BASE, "", java.util.List.of()));
    }

    private Response importRows(Request request) {
        String csv = request.form("csv");
        OphthalmologyDietPlanImporter.Result result = new OphthalmologyDietPlanImporter(service).run(csv);
        if (!result.problems().isEmpty()) {
            return Response.html(422, OphthalmologyDietPlanImporter.page(request, OphthalmologyDietPlanViews.BASE, csv, result.problems()));
        }
        request.session().flash("Imported " + result.imported() + " row(s)");
        return Response.redirect(OphthalmologyDietPlanViews.BASE);
    }

    private Response export(Request request) {
        return Response.csv("diet-plans.csv", service.exportCsv());
    }
}
