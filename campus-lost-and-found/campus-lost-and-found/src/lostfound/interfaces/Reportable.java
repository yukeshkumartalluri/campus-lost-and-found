package lostfound.interfaces;

/**
 * Objects that can be written into an exported report file.
 */
public interface Reportable {

    /** One human readable line used in the TXT report. */
    String toReportLine();

    /** Column values used in the CSV report. */
    String[] toReportColumns();
}
