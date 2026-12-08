package rescue;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class IncidentFileManager extends CsvFileManager {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private int highestIdNumber = 0;

    public IncidentFileManager(String filePath) {
        super(filePath);
    }

    public int getHighestIdNumber() {
        return highestIdNumber;
    }

    @Override
    protected String getHeader() {
        return "incidentId,reportedAt,animalType,species,condition,animalCount,immediateDanger,area,locationType,locationDescription,requiredEquipment,reporterName,reporterPhone,status,assignedTeamId,outcome";
    }

    public List<RescueIncident> loadIncidents(List<RescueTeam> teams) throws DataFileException {
        List<String> rows = readRows();
        List<RescueIncident> incidents = new ArrayList<>();
        Set<String> seenIds = new HashSet<>();

        for (int i = 0; i < rows.size(); i++) {
            int lineNumber = i + 2;
            String row = rows.get(i);
            if (row.trim().isEmpty()) {
                continue;
            }

            try {
                String[] cells = row.split(",", -1);
                if (cells.length > 0 && cells[0].startsWith("INC-")) {
                    int num = Integer.parseInt(cells[0].substring(4));
                    if (num > highestIdNumber) {
                        highestIdNumber = num;
                    }
                }
            } catch (NumberFormatException ignored) {
                // Garbage ID will be rejected by parseIncident
            }

            try {
                RescueIncident incident = parseIncident(lineNumber, row, teams, seenIds);
                incidents.add(incident);
            } catch (InvalidCsvDataException | DuplicateIncidentIdException e) {
                boolean saved = saveRejectedRow(lineNumber, row, e.getMessage());
                if (!saved) {
                    throw new DataFileException("Stopped: could not add invalid row to rejected.csv.");
                }
                warnings.add("Rejected row " + lineNumber + ": " + e.getMessage());
            }
        }
        return incidents;
    }

    public void saveIncidents(List<RescueIncident> incidents) throws DataFileException {
        List<String> rows = new ArrayList<>();
        for (RescueIncident incident : incidents) {
            rows.add(toRow(incident));
        }
        writeRows(rows);
    }

    private RescueIncident parseIncident(int lineNumber, String row, List<RescueTeam> teams, Set<String> seenIds)
            throws InvalidCsvDataException, DuplicateIncidentIdException {
        try {
            String[] cells = row.split(",", -1);
            if (cells.length != 16) {
                throw new IllegalArgumentException("Expected 16 columns, found " + cells.length);
            }

            String incidentId = cells[0].trim();
            if (!incidentId.matches("INC-\\d{4}")) {
                throw new IllegalArgumentException("Invalid incident ID format: " + incidentId);
            }
            if (seenIds.contains(incidentId)) {
                throw new DuplicateIncidentIdException("Duplicate incident ID: " + incidentId);
            }
            seenIds.add(incidentId);

            LocalDateTime reportedAt = LocalDateTime.parse(cells[1].trim(), DATE_FORMATTER);
            RescueIncident incident = parseIncidentDetails(lineNumber, Arrays.asList(cells), 2, reportedAt);
            incident.assignId(incidentId);

            IncidentStatus status = IncidentStatus.fromText(cells[13]);
            String assignedTeamId = cells[14].trim();
            String outcome = cells[15].trim();

            RescueTeam team = null;
            if (!assignedTeamId.isEmpty()) {
                for (RescueTeam t : teams) {
                    if (t.getTeamId().equals(assignedTeamId)) {
                        team = t;
                        break;
                    }
                }
                if (team == null) {
                    throw new IllegalArgumentException("Unknown team ID: " + assignedTeamId);
                }
            }

            if (status == IncidentStatus.PENDING_ASSIGNMENT || status == IncidentStatus.CANCELLED) {
                if (team != null) {
                    throw new IllegalArgumentException("Pending/Cancelled incidents must not name a team.");
                }
                if (!outcome.isEmpty()) {
                    throw new IllegalArgumentException("Pending/Cancelled incidents must not have an outcome.");
                }
            } else {
                if (team == null) {
                    throw new IllegalArgumentException(status + " incidents must name a team.");
                }
                if (status == IncidentStatus.COMPLETED && outcome.isEmpty()) {
                    throw new IllegalArgumentException("Completed incidents must have an outcome.");
                }
                if (status != IncidentStatus.COMPLETED && !outcome.isEmpty()) {
                    throw new IllegalArgumentException("Only Completed incidents may have an outcome.");
                }
            }

            incident.restoreState(status, team, outcome.isEmpty() ? null : outcome);
            if (team != null) {
                team.addIncident(incident);
            }

            return incident;
        } catch (Exception e) {
            if (e instanceof DuplicateIncidentIdException) {
                throw (DuplicateIncidentIdException) e;
            }
            throw new InvalidCsvDataException("incidents.csv", lineNumber, e.getMessage());
        }
    }

    private String toRow(RescueIncident inc) {
        StringBuilder sb = new StringBuilder();
        sb.append(inc.getIncidentId()).append(",");
        sb.append(inc.getReportedAt().format(DATE_FORMATTER)).append(",");
        sb.append(inc.getAnimal().getType().name()).append(",");
        sb.append(inc.getAnimal().getSpecies()).append(",");
        sb.append(inc.getCondition().name()).append(",");
        sb.append(inc.getAnimalCount()).append(",");
        sb.append(inc.isImmediateDanger()).append(",");
        sb.append(inc.getLocation().getArea().name()).append(",");
        sb.append(inc.getLocation().getType().name()).append(",");
        sb.append(inc.getLocation().getDescription()).append(",");
        sb.append(joinList(inc.getRequiredEquipment())).append(",");
        sb.append(inc.getReporter().getName()).append(",");
        sb.append(inc.getReporter().getPhone()).append(",");
        sb.append(inc.getStatus().name()).append(",");
        sb.append(inc.getAssignedTeam() == null ? "" : inc.getAssignedTeam().getTeamId()).append(",");
        sb.append(inc.getOutcome() == null ? "" : inc.getOutcome());
        return sb.toString();
    }
}