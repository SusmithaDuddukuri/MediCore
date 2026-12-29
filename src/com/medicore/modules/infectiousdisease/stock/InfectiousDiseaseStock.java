package com.medicore.modules.infectiousdisease.stock;

import com.medicore.web.Json;

import java.util.LinkedHashMap;
import java.util.Map;

/** One entry of the inventory register. */
public record InfectiousDiseaseStock(
        long id,
        String itemName,
        String batch,
        String quantity,
        String reorderLevel,
        String unitPrice,
        String expiresOn,
        String supplier,
        String notes) {

    /** Cells in the order they are stored on disk. */
    public String[] encode() {
        return new String[]{
                Long.toString(id),
                itemName,
                batch,
                quantity,
                reorderLevel,
                unitPrice,
                expiresOn,
                supplier,
                notes};
    }

    public static InfectiousDiseaseStock decode(String[] cells) {
        return new InfectiousDiseaseStock(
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

    public static InfectiousDiseaseStock fromForm(long id, Map<String, String> form) {
        return new InfectiousDiseaseStock(
                id,
                form.getOrDefault("itemName", "").trim(),
                form.getOrDefault("batch", "").trim(),
                form.getOrDefault("quantity", "").trim(),
                form.getOrDefault("reorderLevel", "").trim(),
                form.getOrDefault("unitPrice", "").trim(),
                form.getOrDefault("expiresOn", "").trim(),
                form.getOrDefault("supplier", "").trim(),
                form.getOrDefault("notes", "").trim());
    }

    public String toJson() {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(id);
        json.append(",\"itemName\":")
                .append(Json.quote(itemName));
        json.append(",\"batch\":")
                .append(Json.quote(batch));
        json.append(",\"quantity\":")
                .append(Json.quote(quantity));
        json.append(",\"reorderLevel\":")
                .append(Json.quote(reorderLevel));
        json.append(",\"unitPrice\":")
                .append(Json.quote(unitPrice));
        json.append(",\"expiresOn\":")
                .append(Json.quote(expiresOn));
        json.append(",\"supplier\":")
                .append(Json.quote(supplier));
        json.append(",\"notes\":")
                .append(Json.quote(notes));
        return json.append('}').toString();
    }

    public Map<String, String> toForm() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("itemName", itemName);
        form.put("batch", batch);
        form.put("quantity", quantity);
        form.put("reorderLevel", reorderLevel);
        form.put("unitPrice", unitPrice);
        form.put("expiresOn", expiresOn);
        form.put("supplier", supplier);
        form.put("notes", notes);
        return form;
    }
}
