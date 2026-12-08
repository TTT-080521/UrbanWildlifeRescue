package rescue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public abstract class CsvFileManager {
    protected String filePath;
    protected List<String> warnings;

    public CsvFileManager(String filePath) {
        this.filePath = filePath;
        this.warnings = new ArrayList<>();
    }

    protected List<String> readRows() throws DataFileException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }
        try {
            List<String> allLines = Files.readAllLines(path);
            if (allLines.isEmpty()) {
                return new ArrayList<>();
            }
            String expectedHeader = getHeader();
            String actualHeader = allLines.get(0);
            if (!expectedHeader.equals(actualHeader)) {
                throw new DataFileException("Incorrect header in " + filePath + ". Expected: " + expectedHeader);
            }
            return new ArrayList<>(allLines.subList(1, allLines.size()));
        } catch (IOException e) {
            throw new DataFileException("Could not read " + filePath, e);
        }
    }

    protected void writeRows(List<String> rows) throws DataFileException {
        Path path = Paths.get(filePath);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            List<String> allLines = new ArrayList<>();
            allLines.add(getHeader());
            allLines.addAll(rows);
            Files.write(path, allLines);
        } catch (IOException e) {
            throw new DataFileException("Could not write to " + filePath, e);
        }
    }

    public boolean saveRejectedRow(int lineNumber, String row, String reason) {
        Path parent = Paths.get(filePath).getParent();
        Path rejectedPath = (parent != null) ? parent.resolve("rejected.csv") : Paths.get("rejected.csv");
        String fileName = Paths.get(filePath).getFileName().toString();

        try {
            if (!Files.exists(rejectedPath)) {
                Files.writeString(rejectedPath, "file,lineNumber,reason,row\n", StandardOpenOption.CREATE);
            }
            String safeReason = reason.replace("\"", "\"\"");
            String safeRow = row.replace("\"", "\"\"");
            String line = fileName + "," + lineNumber + ",\"" + safeReason + "\",\"" + safeRow + "\"\n";

            Files.writeString(rejectedPath, line, StandardOpenOption.APPEND);
            return true;
        } catch (IOException e) {
            warnings.add("Failed to write to rejected.csv: " + e.getMessage());
            return false;
        }
    }

    protected RescueIncident parseIncidentDetails(int lineNumber, List<String> cells, int first, LocalDateTime reportedAt) throws InvalidCsvDataException {
        try {
            if (cells.size() < first + 11) {
                throw new IllegalArgumentException("Not enough columns (expected at least " + (first + 11) + ")");
            }
            AnimalType type = AnimalType.fromText(cells.get(first));
            String species = cells.get(first + 1);
            AnimalCondition condition = AnimalCondition.fromText(cells.get(first + 2));
            int count = Integer.parseInt(cells.get(first + 3));
            boolean danger = Boolean.parseBoolean(cells.get(first + 4));
            Area area = Area.fromText(cells.get(first + 5));
            LocationType locType = LocationType.fromText(cells.get(first + 6));
            String locDesc = cells.get(first + 7);
            String equipStr = cells.get(first + 8);
            String repName = cells.get(first + 9);
            String repPhone = cells.get(first + 10);

            Set<Equipment> equipment = EnumSet.noneOf(Equipment.class);
            for (String eq : splitList(equipStr)) {
                equipment.add(Equipment.fromText(eq));
            }

            return new RescueIncident(reportedAt, type, species, condition, count, danger, locDesc, area, locType, equipment, repName, repPhone);
        } catch (Exception e) {
            String fileName = Paths.get(filePath).getFileName().toString();
            throw new InvalidCsvDataException(fileName, lineNumber, e.getMessage());
        }
    }

    protected List<String> splitList(String cell) {
        List<String> list = new ArrayList<>();
        if (cell != null && !cell.trim().isEmpty()) {
            for (String item : cell.split(";", -1)) {
                if (!item.trim().isEmpty()) {
                    list.add(item.trim());
                }
            }
        }
        return list;
    }

    protected String joinList(Collection<?> items) {
        StringBuilder sb = new StringBuilder();
        for (Object item : items) {
            if (sb.length() > 0) {
                sb.append(";");
            }
            sb.append(item.toString());
        }
        return sb.toString();
    }

    public List<String> getWarnings() {
        return Collections.unmodifiableList(new ArrayList<>(warnings));
    }

    protected abstract String getHeader();
}