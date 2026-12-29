package com.medicore.core;

public record Doctor(long id, String name, String department, String phone, String email, String fee) {
    String[] encode() { return new String[]{Long.toString(id), name, department, phone, email, fee}; }
    static Doctor decode(String[] c) { return new Doctor(Long.parseLong(c[0]), c[1], c[2], c[3], c[4], c[5]); }
}
