package com.medicore.modules.infectiousdisease.vitalsign;

import com.medicore.web.Json;

import java.util.LinkedHashMap;
import java.util.Map;

/** One entry of the vital signs register. */
public record InfectiousDiseaseVitalSign(
        long id,
        String patientName,
        String recordedOn,
        String pulse,
        String systolic,
        String diastolic,
        String oxygen,
        String recordedBy,
        String notes) {

    /** Cells in the order they are stored on disk. */
    public String[] encode() {
        return new String[]{
                Long.toString(id),
                patientName,
                recordedOn,
                pulse,
                systolic,
                diastolic,
                oxygen,
                recordedBy,
                notes};
    }

    public static InfectiousDiseaseVitalSign decode(String[] cells) {
        return new InfectiousDiseaseVitalSign(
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

    public static InfectiousDiseaseVitalSign fromForm(long id, Map<String, String> form) {
        return new InfectiousDiseaseVitalSign(
                id,
                form.getOrDefault("patientName", "").trim(),
                form.getOrDefault("recordedOn", "").trim(),
                form.getOrDefault("pulse", "").trim(),
                form.getOrDefault("systolic", "").trim(),
                form.getOrDefault("diastolic", "").trim(),
                form.getOrDefault("oxygen", "").trim(),
                form.getOrDefault("recordedBy", "").trim(),
                form.getOrDefault("notes", "").trim());
    }

    public String toJson() {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(id);
        json.append(",\"patientName\":")
                .append(Json.quote(patientName));
        json.append(",\"recordedOn\":")
                .append(Json.quote(recordedOn));
        json.append(",\"pulse\":")
                .append(Json.quote(pulse));
        json.append(",\"systolic\":")
                .append(Json.quote(systolic));
        json.append(",\"diastolic\":")
                .append(Json.quote(diastolic));
        json.append(",\"oxygen\":")
                .append(Json.quote(oxygen));
        json.append(",\"recordedBy\":")
                .append(Json.quote(recordedBy));
        json.append(",\"notes\":")
                .append(Json.quote(notes));
        return json.append('}').toString();
    }

    public Map<String, String> toForm() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", patientName);
        form.put("recordedOn", recordedOn);
        form.put("pulse", pulse);
        form.put("systolic", systolic);
        form.put("diastolic", diastolic);
        form.put("oxygen", oxygen);
        form.put("recordedBy", recordedBy);
        form.put("notes", notes);
        return form;
    }
}
