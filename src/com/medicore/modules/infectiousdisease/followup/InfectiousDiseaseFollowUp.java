package com.medicore.modules.infectiousdisease.followup;

import com.medicore.web.Json;

import java.util.LinkedHashMap;
import java.util.Map;

/** One entry of the follow-ups register. */
public record InfectiousDiseaseFollowUp(
        long id,
        String patientName,
        String dueOn,
        String doctor,
        String mode,
        String phone,
        String email,
        String attempts,
        String notes) {

    /** Cells in the order they are stored on disk. */
    public String[] encode() {
        return new String[]{
                Long.toString(id),
                patientName,
                dueOn,
                doctor,
                mode,
                phone,
                email,
                attempts,
                notes};
    }

    public static InfectiousDiseaseFollowUp decode(String[] cells) {
        return new InfectiousDiseaseFollowUp(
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

    public static InfectiousDiseaseFollowUp fromForm(long id, Map<String, String> form) {
        return new InfectiousDiseaseFollowUp(
                id,
                form.getOrDefault("patientName", "").trim(),
                form.getOrDefault("dueOn", "").trim(),
                form.getOrDefault("doctor", "").trim(),
                form.getOrDefault("mode", "").trim(),
                form.getOrDefault("phone", "").trim(),
                form.getOrDefault("email", "").trim(),
                form.getOrDefault("attempts", "").trim(),
                form.getOrDefault("notes", "").trim());
    }

    public String toJson() {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(id);
        json.append(",\"patientName\":")
                .append(Json.quote(patientName));
        json.append(",\"dueOn\":")
                .append(Json.quote(dueOn));
        json.append(",\"doctor\":")
                .append(Json.quote(doctor));
        json.append(",\"mode\":")
                .append(Json.quote(mode));
        json.append(",\"phone\":")
                .append(Json.quote(phone));
        json.append(",\"email\":")
                .append(Json.quote(email));
        json.append(",\"attempts\":")
                .append(Json.quote(attempts));
        json.append(",\"notes\":")
                .append(Json.quote(notes));
        return json.append('}').toString();
    }

    public Map<String, String> toForm() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", patientName);
        form.put("dueOn", dueOn);
        form.put("doctor", doctor);
        form.put("mode", mode);
        form.put("phone", phone);
        form.put("email", email);
        form.put("attempts", attempts);
        form.put("notes", notes);
        return form;
    }
}
