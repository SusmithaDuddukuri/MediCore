package com.medicore.core;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Bill(long id, long patientId, String date, String description, String amount, String taxPercent, String status) {
    public BigDecimal total() {
        BigDecimal base = new BigDecimal(amount);
        BigDecimal tax = base.multiply(new BigDecimal(taxPercent)).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return base.add(tax).setScale(2, RoundingMode.HALF_UP);
    }
    String[] encode() {
        return new String[]{Long.toString(id), Long.toString(patientId), date, description, amount, taxPercent, status};
    }
    static Bill decode(String[] c) {
        return new Bill(Long.parseLong(c[0]), Long.parseLong(c[1]), c[2], c[3], c[4], c[5], c[6]);
    }
}
