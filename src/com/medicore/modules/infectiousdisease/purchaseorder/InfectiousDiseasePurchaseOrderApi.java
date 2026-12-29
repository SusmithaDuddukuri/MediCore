package com.medicore.modules.infectiousdisease.purchaseorder;

import com.medicore.data.Page;
import com.medicore.web.Json;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/** REST endpoints for purchase orders. */
public final class InfectiousDiseasePurchaseOrderApi {
    static final String BASE = "/api/departments/infectious-disease/purchases";

    private final InfectiousDiseasePurchaseOrderService service;

    public InfectiousDiseasePurchaseOrderApi(InfectiousDiseasePurchaseOrderService service) {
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
        Page<InfectiousDiseasePurchaseOrder> page = service.search(request.query(), request.page());
        String items = page.items().stream().map(InfectiousDiseasePurchaseOrder::toJson).collect(Collectors.joining(","));
        return Response.json(200, "{\"page\":" + page.number() + ",\"pages\":" + page.pages()
                + ",\"total\":" + page.total() + ",\"items\":[" + items + "]}");
    }

    private Response read(Request request) {
        InfectiousDiseasePurchaseOrder row = service.find(request.id()).orElseThrow(NotFoundException::new);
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
        InfectiousDiseasePurchaseOrder row = service.update(request.id(), values).orElseThrow(NotFoundException::new);
        return Response.json(200, row.toJson());
    }

    private Response delete(Request request) {
        if (!request.session().isAdmin()) return Response.json(403, "{\"error\":\"Administrators only\"}");
        if (!service.delete(request.id())) throw new NotFoundException();
        return Response.json(200, "{\"deleted\":true}");
    }
}
