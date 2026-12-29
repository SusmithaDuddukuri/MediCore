package com.medicore.modules.infectiousdisease.equipment;

import com.medicore.web.Json;

import java.util.LinkedHashMap;
import java.util.Map;

/** One entry of the equipment register. */
public record InfectiousDiseaseEquipment(
        long id,
        String itemName,
        String serialNumber,
        String purchasedOn,
        String cost,
        String condition,
        String location,
        String warrantyMonths,
        String notes) {

    /** Cells in the order they are stored on disk. */
    public String[] encode() {
        return new String[]{
                Long.toString(id),
                itemName,
                serialNumber,
                purchasedOn,
                cost,
                condition,
                location,
                warrantyMonths,
                notes};
    }

    public static InfectiousDiseaseEquipment decode(String[] cells) {
        return new InfectiousDiseaseEquipment(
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

    public static InfectiousDiseaseEquipment fromForm(long id, Map<String, String> form) {
        return new InfectiousDiseaseEquipment(
                id,
                form.getOrDefault("itemName", "").trim(),
                form.getOrDefault("serialNumber", "").trim(),
                form.getOrDefault("purchasedOn", "").trim(),
                form.getOrDefault("cost", "").trim(),
                form.getOrDefault("condition", "").trim(),
                form.getOrDefault("location", "").trim(),
                form.getOrDefault("warrantyMonths", "").trim(),
                form.getOrDefault("notes", "").trim());
    }

    public String toJson() {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(id);
        json.append(",\"itemName\":")
                .append(Json.quote(itemName));
        json.append(",\"serialNumber\":")
                .append(Json.quote(serialNumber));
        json.append(",\"purchasedOn\":")
                .append(Json.quote(purchasedOn));
        json.append(",\"cost\":")
                .append(Json.quote(cost));
        json.append(",\"condition\":")
                .append(Json.quote(condition));
        json.append(",\"location\":")
                .append(Json.quote(location));
        json.append(",\"warrantyMonths\":")
                .append(Json.quote(warrantyMonths));
        json.append(",\"notes\":")
                .append(Json.quote(notes));
        return json.append('}').toString();
    }

    public Map<String, String> toForm() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("itemName", itemName);
        form.put("serialNumber", serialNumber);
        form.put("purchasedOn", purchasedOn);
        form.put("cost", cost);
        form.put("condition", condition);
        form.put("location", location);
        form.put("warrantyMonths", warrantyMonths);
        form.put("notes", notes);
        return form;
    }
}
