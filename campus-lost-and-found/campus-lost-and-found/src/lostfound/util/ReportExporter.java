package lostfound.util;

import lostfound.interfaces.Reportable;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Exports any list of Reportable objects to a TXT or CSV file.
 * Uses a bounded wildcard (List<? extends Reportable>) so the same method
 * works for List<Item>, List<Claim>, List<LostItem>, ...
 */
public final class ReportExporter {

    private ReportExporter() { }

    public static void exportText(File file, String title, List<? extends Reportable> rows)
            throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            bw.write("CAMPUS LOST & FOUND - " + title.toUpperCase());
            bw.newLine();
            bw.write("Generated: " + LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")));
            bw.newLine();
            bw.write("Total records: " + rows.size());
            bw.newLine();
            bw.write("-".repeat(120));
            bw.newLine();
            for (Reportable r : rows) {
                bw.write(r.toReportLine());
                bw.newLine();
            }
        }
    }

    public static void exportCsv(File file, String[] header, List<? extends Reportable> rows)
            throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            bw.write(CsvUtil.toLine(header));
            bw.newLine();
            for (Reportable r : rows) {
                bw.write(CsvUtil.toLine(r.toReportColumns()));
                bw.newLine();
            }
        }
    }
}
