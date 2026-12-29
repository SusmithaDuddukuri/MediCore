package com.medicore.modules.infectiousdisease.claim;

import com.medicore.web.Json;

import java.util.LinkedHashMap;
import java.util.Map;

/** One entry of the insurance claims register. */
public record InfectiousDiseaseClaim(
        long id,
        String patientName,
        String insurer,
        String policyNumber,
        String filedOn,
        String claimed,
        String approved,
        String stage,
        String remarks) {

    /** Cells in the order they are stored on disk. */
    public String[] encode() {
        return new String[]{
                Long.toString(id),
                patientName,
                insurer,
                policyNumber,
                filedOn,
                claimed,
                approved,
                stage,
                remarks};
    }

    public static InfectiousDiseaseClaim decode(String[] cells) {
        return new InfectiousDiseaseClaim(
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

    public static InfectiousDiseaseClaim fromForm(long id, Map<String, String> form) {
        return new InfectiousDiseaseClaim(
                id,
                form.getOrDefault("patientName", "").trim(),
                form.getOrDefault("insurer", "").trim(),
                form.getOrDefault("policyNumber", "").trim(),
                form.getOrDefault("filedOn", "").trim(),
                form.getOrDefault("claimed", "").trim(),
                form.getOrDefault("approved", "").trim(),
                form.getOrDefault("stage", "").trim(),
                form.getOrDefault("remarks", "").trim());
    }

    public String toJson() {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(id);
        json.append(",\"patientName\":")
                .append(Json.quote(patientName));
        json.append(",\"insurer\":")
                .append(Json.quote(insurer));
        json.append(",\"policyNumber\":")
                .append(Json.quote(policyNumber));
        json.append(",\"filedOn\":")
                .append(Json.quote(filedOn));
        json.append(",\"claimed\":")
                .append(Json.quote(claimed));
        json.append(",\"approved\":")
                .append(Json.quote(approved));
        json.append(",\"stage\":")
                .append(Json.quote(stage));
        json.append(",\"remarks\":")
                .append(Json.quote(remarks));
        return json.append('}').toString();
    }

    public Map<String, String> toForm() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", patientName);
        form.put("insurer", insurer);
        form.put("policyNumber", policyNumber);
        form.put("filedOn", filedOn);
        form.put("claimed", claimed);
        form.put("approved", approved);
        form.put("stage", stage);
        form.put("remarks", remarks);
        return form;
    }
}
