package com.medicore.modules.infectiousdisease.purchaseorder;

import com.medicore.web.Json;

import java.util.LinkedHashMap;
import java.util.Map;

/** One entry of the purchase orders register. */
public record InfectiousDiseasePurchaseOrder(
        long id,
        String itemName,
        String supplier,
        String orderedOn,
        String quantity,
        String unitPrice,
        String approval,
        String requestedBy,
        String justification) {

    /** Cells in the order they are stored on disk. */
    public String[] encode() {
        return new String[]{
                Long.toString(id),
                itemName,
                supplier,
                orderedOn,
                quantity,
                unitPrice,
                approval,
                requestedBy,
                justification};
    }

    public static InfectiousDiseasePurchaseOrder decode(String[] cells) {
        return new InfectiousDiseasePurchaseOrder(
                Long.parseLong(cells[0]),
                cells[1],
                cells[2],
                cells[3],
                cells[4],
                cells[5],
                cells[6],
                cells[7],
                cells[8]);
    }

    public static InfectiousDiseasePurchaseOrder fromForm(long id, Map<String, String> form) {
        return new InfectiousDiseasePurchaseOrder(
                id,
                form.getOrDefault("itemName", "").trim(),
                form.getOrDefault("supplier", "").trim(),
                form.getOrDefault("orderedOn", "").trim(),
                form.getOrDefault("quantity", "").trim(),
                form.getOrDefault("unitPrice", "").trim(),
                form.getOrDefault("approval", "").trim(),
                form.getOrDefault("requestedBy", "").trim(),
                form.getOrDefault("justification", "").trim());
    }

    public String toJson() {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(id);
        json.append(",\"itemName\":")
                .append(Json.quote(itemName));
        json.append(",\"supplier\":")
                .append(Json.quote(supplier));
        json.append(",\"orderedOn\":")
                .append(Json.quote(orderedOn));
        json.append(",\"quantity\":")
                .append(Json.quote(quantity));
        json.append(",\"unitPrice\":")
                .append(Json.quote(unitPrice));
        json.append(",\"approval\":")
                .append(Json.quote(approval));
        json.append(",\"requestedBy\":")
                .append(Json.quote(requestedBy));
        json.append(",\"justification\":")
                .append(Json.quote(justification));
        return json.append('}').toString();
    }

    public Map<String, String> toForm() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("itemName", itemName);
        form.put("supplier", supplier);
        form.put("orderedOn", orderedOn);
        form.put("quantity", quantity);
        form.put("unitPrice", unitPrice);
        form.put("approval", approval);
        form.put("requestedBy", requestedBy);
        form.put("justification", justification);
        return form;
    }
}
