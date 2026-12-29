package com.medicore.modules.infectiousdisease.training;

import com.medicore.web.Json;

import java.util.LinkedHashMap;
import java.util.Map;

/** One entry of the staff trainings register. */
public record InfectiousDiseaseTraining(
        long id,
        String topic,
        String trainer,
        String heldOn,
        String seats,
        String mode,
        String budget,
        String contactEmail,
        String agenda) {

    /** Cells in the order they are stored on disk. */
    public String[] encode() {
        return new String[]{
                Long.toString(id),
                topic,
                trainer,
                heldOn,
                seats,
                mode,
                budget,
                contactEmail,
                agenda};
    }

    public static InfectiousDiseaseTraining decode(String[] cells) {
        return new InfectiousDiseaseTraining(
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

    public static InfectiousDiseaseTraining fromForm(long id, Map<String, String> form) {
        return new InfectiousDiseaseTraining(
                id,
                form.getOrDefault("topic", "").trim(),
                form.getOrDefault("trainer", "").trim(),
                form.getOrDefault("heldOn", "").trim(),
                form.getOrDefault("seats", "").trim(),
                form.getOrDefault("mode", "").trim(),
                form.getOrDefault("budget", "").trim(),
                form.getOrDefault("contactEmail", "").trim(),
                form.getOrDefault("agenda", "").trim());
    }

    public String toJson() {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(id);
        json.append(",\"topic\":")
                .append(Json.quote(topic));
        json.append(",\"trainer\":")
                .append(Json.quote(trainer));
        json.append(",\"heldOn\":")
                .append(Json.quote(heldOn));
        json.append(",\"seats\":")
                .append(Json.quote(seats));
        json.append(",\"mode\":")
                .append(Json.quote(mode));
        json.append(",\"budget\":")
                .append(Json.quote(budget));
        json.append(",\"contactEmail\":")
                .append(Json.quote(contactEmail));
        json.append(",\"agenda\":")
                .append(Json.quote(agenda));
        return json.append('}').toString();
    }

    public Map<String, String> toForm() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("topic", topic);
        form.put("trainer", trainer);
        form.put("heldOn", heldOn);
        form.put("seats", seats);
        form.put("mode", mode);
        form.put("budget", budget);
        form.put("contactEmail", contactEmail);
        form.put("agenda", agenda);
        return form;
    }
}
