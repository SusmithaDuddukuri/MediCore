package com.medicore.modules.infectiousdisease.dietplan;

import com.medicore.web.Json;

import java.util.LinkedHashMap;
import java.util.Map;

/** One entry of the diet plans register. */
public record InfectiousDiseaseDietPlan(
        long id,
        String patientName,
        String startDate,
        String dietType,
        String mealsPerDay,
        String dietitian,
        String costPerDay,
        String days,
        String instructions) {

    /** Cells in the order they are stored on disk. */
    public String[] encode() {
        return new String[]{
                Long.toString(id),
                patientName,
                startDate,
                dietType,
                mealsPerDay,
                dietitian,
                costPerDay,
                days,
                instructions};
    }

    public static InfectiousDiseaseDietPlan decode(String[] cells) {
        return new InfectiousDiseaseDietPlan(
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

    public static InfectiousDiseaseDietPlan fromForm(long id, Map<String, String> form) {
        return new InfectiousDiseaseDietPlan(
                id,
                form.getOrDefault("patientName", "").trim(),
                form.getOrDefault("startDate", "").trim(),
                form.getOrDefault("dietType", "").trim(),
                form.getOrDefault("mealsPerDay", "").trim(),
                form.getOrDefault("dietitian", "").trim(),
                form.getOrDefault("costPerDay", "").trim(),
                form.getOrDefault("days", "").trim(),
                form.getOrDefault("instructions", "").trim());
    }

    public String toJson() {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(id);
        json.append(",\"patientName\":")
                .append(Json.quote(patientName));
        json.append(",\"startDate\":")
                .append(Json.quote(startDate));
        json.append(",\"dietType\":")
                .append(Json.quote(dietType));
        json.append(",\"mealsPerDay\":")
                .append(Json.quote(mealsPerDay));
        json.append(",\"dietitian\":")
                .append(Json.quote(dietitian));
        json.append(",\"costPerDay\":")
                .append(Json.quote(costPerDay));
        json.append(",\"days\":")
                .append(Json.quote(days));
        json.append(",\"instructions\":")
                .append(Json.quote(instructions));
        return json.append('}').toString();
    }

    public Map<String, String> toForm() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", patientName);
        form.put("startDate", startDate);
        form.put("dietType", dietType);
        form.put("mealsPerDay", mealsPerDay);
        form.put("dietitian", dietitian);
        form.put("costPerDay", costPerDay);
        form.put("days", days);
        form.put("instructions", instructions);
        return form;
    }
}
