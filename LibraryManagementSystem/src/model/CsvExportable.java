package model;

/**
 * Interface representing any domain entity that can be exported to a CSV report
 * row.
 */
public interface CsvExportable {

    /**
     * Returns the CSV header row representing the entity's columns.
     *
     * @return comma-separated header line
     */
    String getCsvHeader();

    /**
     * Returns the formatted CSV row for this entity instance.
     *
     * @return comma-separated data line with properly escaped fields
     */
    String toCsvRow();
}