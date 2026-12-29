package com.medicore.modules.infectiousdisease.maintenance;

import com.medicore.web.Json;

import java.util.LinkedHashMap;
import java.util.Map;

/** One entry of the maintenance requests register. */
public record InfectiousDiseaseMaintenance(
        long id,
        String itemName,
        String reportedOn,
        String reportedBy,
        String severity,
        String technician,
        String estimate,
        String downtimeHours,
        String problem) {

    /** Cells in the order they are stored on disk. */
    public String[] encode() {
        return new String[]{
                Long.toString(id),
                itemName,
                reportedOn,
                reportedBy,
                severity,
                technician,
                estimate,
                downtimeHours,
                problem};
    }

    public static InfectiousDiseaseMaintenance decode(String[] cells) {
        return new InfectiousDiseaseMaintenance(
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

    public static InfectiousDiseaseMaintenance fromForm(long id, Map<String, String> form) {
        return new InfectiousDiseaseMaintenance(
                id,
                form.getOrDefault("itemName", "").trim(),
                form.getOrDefault("reportedOn", "").trim(),
                form.getOrDefault("reportedBy", "").trim(),
                form.getOrDefault("severity", "").trim(),
                form.getOrDefault("technician", "").trim(),
                form.getOrDefault("estimate", "").trim(),
                form.getOrDefault("downtimeHours", "").trim(),
                form.getOrDefault("problem", "").trim());
    }

    public String toJson() {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(id);
        json.append(",\"itemName\":")
                .append(Json.quote(itemName));
        json.append(",\"reportedOn\":")
                .append(Json.quote(reportedOn));
        json.append(",\"reportedBy\":")
                .append(Json.quote(reportedBy));
        json.append(",\"severity\":")
                .append(Json.quote(severity));
        json.append(",\"technician\":")
                .append(Json.quote(technician));
        json.append(",\"estimate\":")
                .append(Json.quote(estimate));
        json.append(",\"downtimeHours\":")
                .append(Json.quote(downtimeHours));
        json.append(",\"problem\":")
                .append(Json.quote(problem));
        return json.append('}').toString();
    }

    public Map<String, String> toForm() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("itemName", itemName);
        form.put("reportedOn", reportedOn);
        form.put("reportedBy", reportedBy);
        form.put("severity", severity);
        form.put("technician", technician);
        form.put("estimate", estimate);
        form.put("downtimeHours", downtimeHours);
        form.put("problem", problem);
        return form;
    }
}
