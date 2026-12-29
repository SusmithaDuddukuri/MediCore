package com.medicore.modules.thoracicsurgery.prescription;

import com.medicore.data.Page;
import com.medicore.web.Json;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/** REST endpoints for prescriptions. */
public final class ThoracicSurgeryPrescriptionApi {
    static final String BASE = "/api/departments/thoracic-surgery/prescriptions";

    private final ThoracicSurgeryPrescriptionService service;

    public ThoracicSurgeryPrescriptionApi(ThoracicSurgeryPrescriptionService service) {
        this.service = service;
    }

    public void register(Router router) {
        router.get(BASE, this::list);
        router.get(BASE + "/{id}", this::read);
        router.post(BASE, this::create);
        router.put(BASE + "/{id}", this::update);
        router.delete(BASE + "/{id}", this::delete);
    }

    private Response list(Request request) {
        Page<ThoracicSurgeryPrescription> page = service.search(request.query(), request.page());
        String items = page.items().stream().map(ThoracicSurgeryPrescription::toJson).collect(Collectors.joining(","));
        return Response.json(200, "{\"page\":" + page.number() + ",\"pages\":" + page.pages()
                + ",\"total\":" + page.total() + ",\"items\":[" + items + "]}");
    }

    private Response read(Request request) {
        ThoracicSurgeryPrescription row = service.find(request.id()).orElseThrow(NotFoundException::new);
        return Response.json(200, row.toJson());
    }

    private Response create(Request request) {
        Map<String, String> values = new LinkedHashMap<>(Json.parse(request.body()));
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) return Response.json(422, Json.object(errors));
        return Response.json(201, service.create(values).toJson());
    }

    private Response update(Request request) {
        service.find(request.id()).orElseThrow(NotFoundException::new);
        Map<String, String> values = new LinkedHashMap<>(Json.parse(request.body()));
        Map<String, String> errors = service.validate(values);
        if (!errors.isEmpty()) return Response.json(422, Json.object(errors));
        ThoracicSurgeryPrescription row = service.update(request.id(), values).orElseThrow(NotFoundException::new);
        return Response.json(200, row.toJson());
    }

    private Response delete(Request request) {
        if (!request.session().isAdmin()) return Response.json(403, "{\"error\":\"Administrators only\"}");
        if (!service.delete(request.id())) throw new NotFoundException();
        return Response.json(200, "{\"deleted\":true}");
    }
}
