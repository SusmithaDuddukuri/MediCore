package com.medicore.modules.infectiousdisease.incident;

import com.medicore.web.Json;

import java.util.LinkedHashMap;
import java.util.Map;

/** One entry of the incident reports register. */
public record InfectiousDiseaseIncident(
        long id,
        String title,
        String occurredOn,
        String place,
        String severity,
        String reportedBy,
        String contactPhone,
        String peopleInvolved,
        String description) {

    /** Cells in the order they are stored on disk. */
    public String[] encode() {
        return new String[]{
                Long.toString(id),
                title,
                occurredOn,
                place,
                severity,
                reportedBy,
                contactPhone,
                peopleInvolved,
                description};
    }

    public static InfectiousDiseaseIncident decode(String[] cells) {
        return new InfectiousDiseaseIncident(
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

    public static InfectiousDiseaseIncident fromForm(long id, Map<String, String> form) {
        return new InfectiousDiseaseIncident(
                id,
                form.getOrDefault("title", "").trim(),
                form.getOrDefault("occurredOn", "").trim(),
                form.getOrDefault("place", "").trim(),
                form.getOrDefault("severity", "").trim(),
                form.getOrDefault("reportedBy", "").trim(),
                form.getOrDefault("contactPhone", "").trim(),
                form.getOrDefault("peopleInvolved", "").trim(),
                form.getOrDefault("description", "").trim());
    }

    public String toJson() {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(id);
        json.append(",\"title\":")
                .append(Json.quote(title));
        json.append(",\"occurredOn\":")
                .append(Json.quote(occurredOn));
        json.append(",\"place\":")
                .append(Json.quote(place));
        json.append(",\"severity\":")
                .append(Json.quote(severity));
        json.append(",\"reportedBy\":")
                .append(Json.quote(reportedBy));
        json.append(",\"contactPhone\":")
                .append(Json.quote(contactPhone));
        json.append(",\"peopleInvolved\":")
                .append(Json.quote(peopleInvolved));
        json.append(",\"description\":")
                .append(Json.quote(description));
        return json.append('}').toString();
    }

    public Map<String, String> toForm() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("title", title);
        form.put("occurredOn", occurredOn);
        form.put("place", place);
        form.put("severity", severity);
        form.put("reportedBy", reportedBy);
        form.put("contactPhone", contactPhone);
        form.put("peopleInvolved", peopleInvolved);
        form.put("description", description);
        return form;
    }
}
