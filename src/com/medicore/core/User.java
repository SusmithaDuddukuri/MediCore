package com.medicore.core;

/** One login account. doctorId links a doctor's login to the Doctors list (0 means none). */
public record User(long id, String username, String role, String salt, String hash, String fullName,
                   String phone, String email, String department, long doctorId, boolean active) {
    String[] encode() {
        return new String[]{Long.toString(id), username, role, salt, hash, fullName, phone, email, department,
                Long.toString(doctorId), Boolean.toString(active)};
    }

    static User decode(String[] c) {
        return new User(Long.parseLong(c[0]), c[1], c[2], c[3], c[4], c[5], c[6], c[7], c[8],
                Long.parseLong(c[9]), Boolean.parseBoolean(c[10]));
    }
}
