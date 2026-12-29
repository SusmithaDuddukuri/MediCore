package com.medicore.data;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Function;

/** A small thread-safe table kept in memory and saved to one tab-separated file. */
public final class Table<T> {
    private final Path file;
    private final Function<T, String[]> encode;
    private final Function<String[], T> decode;
    private final TreeMap<Long, T> rows = new TreeMap<>();
    private long lastId;

    public Table(Path dir, String name, Function<T, String[]> encode, Function<String[], T> decode) {
        this.file = dir.resolve(name + ".tsv");
        this.encode = encode;
        this.decode = decode;
        load();
    }

    public synchronized long nextId() { return ++lastId; }

    public synchronized void save(long id, T row) {
        T previous = rows.put(id, row);
        lastId = Math.max(lastId, id);
        try {
            flush();
        } catch (UncheckedIOException e) {
            if (previous == null) rows.remove(id); else rows.put(id, previous);
            throw e;
        }
    }

    public synchronized Optional<T> find(long id) { return Optional.ofNullable(rows.get(id)); }
    public synchronized List<T> all() { return new ArrayList<>(rows.values()); }
    public synchronized int count() { return rows.size(); }

    public synchronized boolean delete(long id) {
        T removed = rows.remove(id);
        if (removed == null) return false;
        flush();
        return true;
    }

    private void load() {
        if (!Files.exists(file)) return;
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            lastId = Long.parseLong(lines.get(0));
            for (String line : lines.subList(1, lines.size())) {
                String[] cells = line.split("\t", -1);
                for (int i = 0; i < cells.length; i++) cells[i] = unescape(cells[i]);
                rows.put(Long.parseLong(cells[0]), decode.apply(cells));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Writes a temporary file first so a crash never leaves half a table. */
    private void flush() {
        StringBuilder out = new StringBuilder().append(lastId).append('\n');
        for (T row : rows.values()) {
            String[] cells = encode.apply(row);
            for (int i = 0; i < cells.length; i++) out.append(i > 0 ? "\t" : "").append(escape(cells[i]));
            out.append('\n');
        }
        try {
            Files.createDirectories(file.getParent());
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temp, out, StandardCharsets.UTF_8);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "\\r");
    }

    private static String unescape(String s) {
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != '\\' || i + 1 == s.length()) { out.append(c); continue; }
            char next = s.charAt(++i);
            out.append(next == 't' ? '\t' : next == 'n' ? '\n' : next == 'r' ? '\r' : next);
        }
        return out.toString();
    }
}
