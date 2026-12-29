package com.medicore.core;

public record Appointment(long id, long patientId, long doctorId, String date, String time, String reason, String status) {
    String[] encode() {
        return new String[]{Long.toString(id), Long.toString(patientId), Long.toString(doctorId), date, time, reason, status};
    }
    static Appointment decode(String[] c) {
        return new Appointment(Long.parseLong(c[0]), Long.parseLong(c[1]), Long.parseLong(c[2]), c[3], c[4], c[5], c[6]);
    }
}
