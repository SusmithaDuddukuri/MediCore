package com.medicore.core;

public record Patient(long id, String name, String gender, String birthDate, String phone, String address) {
    String[] encode() { return new String[]{Long.toString(id), name, gender, birthDate, phone, address}; }
    static Patient decode(String[] c) { return new Patient(Long.parseLong(c[0]), c[1], c[2], c[3], c[4], c[5]); }
}
