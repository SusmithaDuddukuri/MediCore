package com.medicore.modules.infectiousdisease.discharge;

import com.medicore.web.Json;

import java.util.LinkedHashMap;
import java.util.Map;

/** One entry of the discharges register. */
public record InfectiousDiseaseDischarge(
        long id,
        String patientName,
        String dischargedOn,
        String doctor,
        String outcome,
        String followUpDays,
        String finalAmount,
        String contactPhone,
        String summary) {

    /** Cells in the order they are stored on disk. */
    public String[] encode() {
        return new String[]{
                Long.toString(id),
                patientName,
                dischargedOn,
                doctor,
                outcome,
                followUpDays,
                finalAmount,
                contactPhone,
                summary};
    }

    public static InfectiousDiseaseDischarge decode(String[] cells) {
        return new InfectiousDiseaseDischarge(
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

    public static InfectiousDiseaseDischarge fromForm(long id, Map<String, String> form) {
        return new InfectiousDiseaseDischarge(
                id,
                form.getOrDefault("patientName", "").trim(),
                form.getOrDefault("dischargedOn", "").trim(),
                form.getOrDefault("doctor", "").trim(),
                form.getOrDefault("outcome", "").trim(),
                form.getOrDefault("followUpDays", "").trim(),
                form.getOrDefault("finalAmount", "").trim(),
                form.getOrDefault("contactPhone", "").trim(),
                form.getOrDefault("summary", "").trim());
    }

    public String toJson() {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(id);
        json.append(",\"patientName\":")
                .append(Json.quote(patientName));
        json.append(",\"dischargedOn\":")
                .append(Json.quote(dischargedOn));
        json.append(",\"doctor\":")
                .append(Json.quote(doctor));
        json.append(",\"outcome\":")
                .append(Json.quote(outcome));
        json.append(",\"followUpDays\":")
                .append(Json.quote(followUpDays));
        json.append(",\"finalAmount\":")
                .append(Json.quote(finalAmount));
        json.append(",\"contactPhone\":")
                .append(Json.quote(contactPhone));
        json.append(",\"summary\":")
                .append(Json.quote(summary));
        return json.append('}').toString();
    }

    public Map<String, String> toForm() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", patientName);
        form.put("dischargedOn", dischargedOn);
        form.put("doctor", doctor);
        form.put("outcome", outcome);
        form.put("followUpDays", followUpDays);
        form.put("finalAmount", finalAmount);
        form.put("contactPhone", contactPhone);
        form.put("summary", summary);
        return form;
    }
}
