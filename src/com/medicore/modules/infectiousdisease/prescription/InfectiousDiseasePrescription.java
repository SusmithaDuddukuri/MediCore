package com.medicore.modules.infectiousdisease.prescription;

import com.medicore.web.Json;

import java.util.LinkedHashMap;
import java.util.Map;

/** One entry of the prescriptions register. */
public record InfectiousDiseasePrescription(
        long id,
        String patientName,
        String medicine,
        String dosage,
        String timesPerDay,
        String days,
        String startDate,
        String prescriber,
        String instructions) {

    /** Cells in the order they are stored on disk. */
    public String[] encode() {
        return new String[]{
                Long.toString(id),
                patientName,
                medicine,
                dosage,
                timesPerDay,
                days,
                startDate,
                prescriber,
                instructions};
    }

    public static InfectiousDiseasePrescription decode(String[] cells) {
        return new InfectiousDiseasePrescription(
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

    public static InfectiousDiseasePrescription fromForm(long id, Map<String, String> form) {
        return new InfectiousDiseasePrescription(
                id,
                form.getOrDefault("patientName", "").trim(),
                form.getOrDefault("medicine", "").trim(),
                form.getOrDefault("dosage", "").trim(),
                form.getOrDefault("timesPerDay", "").trim(),
                form.getOrDefault("days", "").trim(),
                form.getOrDefault("startDate", "").trim(),
                form.getOrDefault("prescriber", "").trim(),
                form.getOrDefault("instructions", "").trim());
    }

    public String toJson() {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(id);
        json.append(",\"patientName\":")
                .append(Json.quote(patientName));
        json.append(",\"medicine\":")
                .append(Json.quote(medicine));
        json.append(",\"dosage\":")
                .append(Json.quote(dosage));
        json.append(",\"timesPerDay\":")
                .append(Json.quote(timesPerDay));
        json.append(",\"days\":")
                .append(Json.quote(days));
        json.append(",\"startDate\":")
                .append(Json.quote(startDate));
        json.append(",\"prescriber\":")
                .append(Json.quote(prescriber));
        json.append(",\"instructions\":")
                .append(Json.quote(instructions));
        return json.append('}').toString();
    }

    public Map<String, String> toForm() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", patientName);
        form.put("medicine", medicine);
        form.put("dosage", dosage);
        form.put("timesPerDay", timesPerDay);
        form.put("days", days);
        form.put("startDate", startDate);
        form.put("prescriber", prescriber);
        form.put("instructions", instructions);
        return form;
    }
}
