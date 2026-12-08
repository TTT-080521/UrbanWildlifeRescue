package rescue;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class IncomingReportFileManager extends CsvFileManager {

    public IncomingReportFileManager(String filePath) {
        super(filePath);
    }

    @Override
    protected String getHeader() {
        return "animalType,species,condition,animalCount,immediateDanger,area,locationType,locationDescription,requiredEquipment,reporterName,reporterPhone";
    }

    public List<String> readReports() throws DataFileException {
        return readRows();
    }

    public void clearReports() throws DataFileException {
        writeRows(new ArrayList<>());
    }

    public void putBackReports(List<String> rows) throws DataFileException {
        writeRows(rows);
    }

    public RescueIncident parseReport(int lineNumber, String row) throws InvalidCsvDataException {
        try {
            String[] cells = row.split(",", -1);
            if (cells.length != 11) {
                throw new IllegalArgumentException("Expected 11 columns, found " + cells.length);
            }

            LocalDateTime now = LocalDateTime.now();

            return parseIncidentDetails(lineNumber, Arrays.asList(cells), 0, now);

        } catch (Exception e) {
            throw new InvalidCsvDataException("incoming_reports.csv", lineNumber, e.getMessage());
        }
    }
}