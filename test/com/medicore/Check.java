package com.medicore;

/** Minimal assertion helper, so no test library is needed. */
public final class Check {
    public static int passed;

    private Check() { }

    public static void that(boolean condition, String what) {
        if (!condition) throw new AssertionError("FAILED: " + what);
        passed++;
    }
}
