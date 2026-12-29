package com.medicore.data;

import java.util.List;

/** One screen of a longer list. */
public record Page<T>(List<T> items, int number, int pages, int total) {
    public static final int SIZE = 10;

    public static <T> Page<T> of(List<T> all, int requested) {
        int pages = Math.max(1, (all.size() + SIZE - 1) / SIZE);
        int number = Math.min(Math.max(1, requested), pages);
        int from = (number - 1) * SIZE;
        return new Page<>(all.subList(from, Math.min(from + SIZE, all.size())), number, pages, all.size());
    }
}
