package com.medicore.modules.infectiousdisease.shift;

import com.medicore.web.Json;

import java.util.LinkedHashMap;
import java.util.Map;

/** One entry of the staff roster register. */
public record InfectiousDiseaseShift(
        long id,
        String staffName,
        String role,
        String shiftDate,
        String shift,
        String hours,
        String phone,
        String email,
        String remarks) {

    /** Cells in the order they are stored on disk. */
    public String[] encode() {
        return new String[]{
                Long.toString(id),
                staffName,
                role,
                shiftDate,
                shift,
                hours,
                phone,
                email,
                remarks};
    }

    public static InfectiousDiseaseShift decode(String[] cells) {
        return new InfectiousDiseaseShift(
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

    public static InfectiousDiseaseShift fromForm(long id, Map<String, String> form) {
        return new InfectiousDiseaseShift(
                id,
                form.getOrDefault("staffName", "").trim(),
                form.getOrDefault("role", "").trim(),
                form.getOrDefault("shiftDate", "").trim(),
                form.getOrDefault("shift", "").trim(),
                form.getOrDefault("hours", "").trim(),
                form.getOrDefault("phone", "").trim(),
                form.getOrDefault("email", "").trim(),
                form.getOrDefault("remarks", "").trim());
    }

    public String toJson() {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(id);
        json.append(",\"staffName\":")
                .append(Json.quote(staffName));
        json.append(",\"role\":")
                .append(Json.quote(role));
        json.append(",\"shiftDate\":")
                .append(Json.quote(shiftDate));
        json.append(",\"shift\":")
                .append(Json.quote(shift));
        json.append(",\"hours\":")
                .append(Json.quote(hours));
        json.append(",\"phone\":")
                .append(Json.quote(phone));
        json.append(",\"email\":")
                .append(Json.quote(email));
        json.append(",\"remarks\":")
                .append(Json.quote(remarks));
        return json.append('}').toString();
    }

    public Map<String, String> toForm() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("staffName", staffName);
        form.put("role", role);
        form.put("shiftDate", shiftDate);
        form.put("shift", shift);
        form.put("hours", hours);
        form.put("phone", phone);
        form.put("email", email);
        form.put("remarks", remarks);
        return form;
    }
}
