package com.medicore.modules.infectiousdisease.laborder;

import com.medicore.web.Json;

import java.util.LinkedHashMap;
import java.util.Map;

/** One entry of the lab orders register. */
public record InfectiousDiseaseLabOrder(
        long id,
        String patientName,
        String testName,
        String orderedOn,
        String orderedBy,
        String sample,
        String price,
        String turnaroundHours,
        String notes) {

    /** Cells in the order they are stored on disk. */
    public String[] encode() {
        return new String[]{
                Long.toString(id),
                patientName,
                testName,
                orderedOn,
                orderedBy,
                sample,
                price,
                turnaroundHours,
                notes};
    }

    public static InfectiousDiseaseLabOrder decode(String[] cells) {
        return new InfectiousDiseaseLabOrder(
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

    public static InfectiousDiseaseLabOrder fromForm(long id, Map<String, String> form) {
        return new InfectiousDiseaseLabOrder(
                id,
                form.getOrDefault("patientName", "").trim(),
                form.getOrDefault("testName", "").trim(),
                form.getOrDefault("orderedOn", "").trim(),
                form.getOrDefault("orderedBy", "").trim(),
                form.getOrDefault("sample", "").trim(),
                form.getOrDefault("price", "").trim(),
                form.getOrDefault("turnaroundHours", "").trim(),
                form.getOrDefault("notes", "").trim());
    }

    public String toJson() {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(id);
        json.append(",\"patientName\":")
                .append(Json.quote(patientName));
        json.append(",\"testName\":")
                .append(Json.quote(testName));
        json.append(",\"orderedOn\":")
                .append(Json.quote(orderedOn));
        json.append(",\"orderedBy\":")
                .append(Json.quote(orderedBy));
        json.append(",\"sample\":")
                .append(Json.quote(sample));
        json.append(",\"price\":")
                .append(Json.quote(price));
        json.append(",\"turnaroundHours\":")
                .append(Json.quote(turnaroundHours));
        json.append(",\"notes\":")
                .append(Json.quote(notes));
        return json.append('}').toString();
    }

    public Map<String, String> toForm() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", patientName);
        form.put("testName", testName);
        form.put("orderedOn", orderedOn);
        form.put("orderedBy", orderedBy);
        form.put("sample", sample);
        form.put("price", price);
        form.put("turnaroundHours", turnaroundHours);
        form.put("notes", notes);
        return form;
    }
}
