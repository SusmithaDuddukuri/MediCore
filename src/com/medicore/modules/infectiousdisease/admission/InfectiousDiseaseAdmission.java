package com.medicore.modules.infectiousdisease.admission;

import com.medicore.web.Json;

import java.util.LinkedHashMap;
import java.util.Map;

/** One entry of the admissions register. */
public record InfectiousDiseaseAdmission(
        long id,
        String patientName,
        String admittedOn,
        String ward,
        String bedNumber,
        String priority,
        String contactPhone,
        String reason,
        String deposit) {

    /** Cells in the order they are stored on disk. */
    public String[] encode() {
        return new String[]{
                Long.toString(id),
                patientName,
                admittedOn,
                ward,
                bedNumber,
                priority,
                contactPhone,
                reason,
                deposit};
    }

    public static InfectiousDiseaseAdmission decode(String[] cells) {
        return new InfectiousDiseaseAdmission(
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

    public static InfectiousDiseaseAdmission fromForm(long id, Map<String, String> form) {
        return new InfectiousDiseaseAdmission(
                id,
                form.getOrDefault("patientName", "").trim(),
                form.getOrDefault("admittedOn", "").trim(),
                form.getOrDefault("ward", "").trim(),
                form.getOrDefault("bedNumber", "").trim(),
                form.getOrDefault("priority", "").trim(),
                form.getOrDefault("contactPhone", "").trim(),
                form.getOrDefault("reason", "").trim(),
                form.getOrDefault("deposit", "").trim());
    }

    public String toJson() {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(id);
        json.append(",\"patientName\":")
                .append(Json.quote(patientName));
        json.append(",\"admittedOn\":")
                .append(Json.quote(admittedOn));
        json.append(",\"ward\":")
                .append(Json.quote(ward));
        json.append(",\"bedNumber\":")
                .append(Json.quote(bedNumber));
        json.append(",\"priority\":")
                .append(Json.quote(priority));
        json.append(",\"contactPhone\":")
                .append(Json.quote(contactPhone));
        json.append(",\"reason\":")
                .append(Json.quote(reason));
        json.append(",\"deposit\":")
                .append(Json.quote(deposit));
        return json.append('}').toString();
    }

    public Map<String, String> toForm() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", patientName);
        form.put("admittedOn", admittedOn);
        form.put("ward", ward);
        form.put("bedNumber", bedNumber);
        form.put("priority", priority);
        form.put("contactPhone", contactPhone);
        form.put("reason", reason);
        form.put("deposit", deposit);
        return form;
    }
}
