package com.diskguard.reader;

import com.diskguard.model.ServerSnapshot;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvValidationException;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public class CsvReader {
    private static final List<String> REQUIRED = List.of("date", "host", "used_gb", "total_gb", "inode_pct");

    public List<ServerSnapshot> read(String path) throws IOException {
        List<ServerSnapshot> snapshots = new ArrayList<>();
        Set<String> seenHostDate = new HashSet<>();
        try (Reader r = Files.newBufferedReader(Path.of(path));
             CSVReader csv = new CSVReaderBuilder(r).build()) {
            String[] header = csv.readNext();
            if (header == null) {
                throw new IllegalArgumentException("CSV is empty: missing header row");
            }
            Map<String, Integer> idx = headerIndex(header);
            validateHeader(idx);

            String[] row;
            int line = 1; // header line
            while ((row = csv.readNext()) != null) {
                line++;
                if (isBlankRow(row)) continue;
                String dateRaw = get(row, idx, "date");
                String host = get(row, idx, "host");
                String usedRaw = get(row, idx, "used_gb");
                String totalRaw = get(row, idx, "total_gb");
                String inodeRaw = get(row, idx, "inode_pct");

                if (dateRaw.isEmpty() || host.isEmpty() || usedRaw.isEmpty() || totalRaw.isEmpty() || inodeRaw.isEmpty()) {
                    throw new IllegalArgumentException("CSV line " + line + ": missing required value");
                }

                LocalDate date;
                try {
                    date = LocalDate.parse(dateRaw);
                } catch (DateTimeParseException e) {
                    throw new IllegalArgumentException("CSV line " + line + ": invalid date '" + dateRaw + "' (expected YYYY-MM-DD)");
                }

                double used = parseDouble(usedRaw, "used_gb", line);
                double total = parseDouble(totalRaw, "total_gb", line);
                double inode = parseDouble(inodeRaw, "inode_pct", line);

                if (used < 0) throw new IllegalArgumentException("CSV line " + line + ": used_gb must not be negative");
                if (total < 0) throw new IllegalArgumentException("CSV line " + line + ": total_gb must not be negative");
                if (total == 0) throw new IllegalArgumentException("CSV line " + line + ": total_gb must not be 0");
                if (used > total) throw new IllegalArgumentException("CSV line " + line + ": used_gb cannot exceed total_gb");
                if (inode < 0 || inode > 100) throw new IllegalArgumentException("CSV line " + line + ": inode_pct must be between 0 and 100");

                String key = host + "\0" + date;
                if (!seenHostDate.add(key)) {
                    throw new IllegalArgumentException("CSV line " + line + ": duplicate snapshot for host '" + host + "' on " + date);
                }

                snapshots.add(new ServerSnapshot(date, host, used, total, inode));
            }
        } catch (CsvValidationException e) {
            throw new IllegalArgumentException("Invalid CSV format: " + e.getMessage(), e);
        }

        snapshots.sort(Comparator.comparing(ServerSnapshot::getDate)
                .thenComparing(ServerSnapshot::getHost));
        return snapshots;
    }

    private static Map<String, Integer> headerIndex(String[] header) {
        Map<String, Integer> idx = new HashMap<>();
        for (int i = 0; i < header.length; i++) {
            String name = header[i] == null ? "" : header[i].trim().toLowerCase(Locale.ROOT).replace("\uFEFF", "");
            if (!name.isEmpty()) idx.put(name, i);
        }
        return idx;
    }

    private static void validateHeader(Map<String, Integer> idx) {
        List<String> missing = new ArrayList<>();
        for (String col : REQUIRED) if (!idx.containsKey(col)) missing.add(col);
        if (!missing.isEmpty()) {
            throw new IllegalArgumentException("CSV missing required column(s): " + String.join(", ", missing));
        }
    }

    private static String get(String[] row, Map<String, Integer> idx, String col) {
        Integer i = idx.get(col);
        if (i == null || i >= row.length || row[i] == null) return "";
        return row[i].trim();
    }

    private static double parseDouble(String raw, String col, int line) {
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("CSV line " + line + ": invalid number for " + col + ": '" + raw + "'");
        }
    }

    private static boolean isBlankRow(String[] row) {
        for (String c : row) {
            if (c != null && !c.trim().isEmpty()) return false;
        }
        return true;
    }
}
