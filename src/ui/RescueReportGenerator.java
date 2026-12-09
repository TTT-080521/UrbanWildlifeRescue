package ui;

import rescue.DataFileException;
import rescue.IncidentStatus;
import rescue.RescueIncident;
import rescue.RescueTeam;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class RescueReportGenerator {
    private String reportPath;

    public RescueReportGenerator(String reportPath) {
        this.reportPath = reportPath;
    }

    public String generateReport(List<RescueIncident> incidents) throws DataFileException {
        String text = buildReport(incidents);
        writeReport(text);
        return reportPath;
    }

    private String buildReport(List<RescueIncident> incidents) {
        List<RescueIncident> open = new ArrayList<>();
        List<RescueIncident> completed = new ArrayList<>();

        for (RescueIncident inc : incidents) {
            if (inc.getStatus() == IncidentStatus.COMPLETED) {
                completed.add(inc);
            } else if (inc.getStatus() == IncidentStatus.PENDING_ASSIGNMENT
                    || inc.getStatus() == IncidentStatus.ASSIGNED
                    || inc.getStatus() == IncidentStatus.IN_PROGRESS) {
                open.add(inc);
            }
        }

        Collections.sort(open, new Comparator<RescueIncident>() {
            @Override
            public int compare(RescueIncident i1, RescueIncident i2) {
                int levelCompare = i1.getPriorityLevel().compareTo(i2.getPriorityLevel());
                if (levelCompare != 0) return levelCompare;

                int timeCompare = i1.getReportedAt().compareTo(i2.getReportedAt());
                if (timeCompare != 0) return timeCompare;

                return i1.getIncidentId().compareTo(i2.getIncidentId());
            }
        });

        StringBuilder sb = new StringBuilder();
        sb.append("=== URBAN WILDLIFE RESCUE REPORT ===\n\n");

        sb.append("--- OPEN INCIDENTS ---\n");
        if (open.isEmpty()) {
            sb.append("None\n");
        } else {
            for (RescueIncident inc : open) {
                appendIncident(sb, inc);
            }
        }

        sb.append("\n");

        sb.append("--- COMPLETED INCIDENTS ---\n");
        if (completed.isEmpty()) {
            sb.append("None\n");
        } else {
            for (RescueIncident inc : completed) {
                appendIncident(sb, inc);
            }
        }

        return sb.toString();
    }

    private void appendIncident(StringBuilder sb, RescueIncident inc) {
        String teamId = (inc.getAssignedTeam() != null) ? inc.getAssignedTeam().getTeamId() : "None";
        String outcome = (inc.getOutcome() != null) ? inc.getOutcome() : "None";

        sb.append("ID: ").append(inc.getIncidentId())
                .append(" | Priority: ").append(inc.getPriorityLevel())
                .append(" | Location: ").append(inc.getLocation().getDescription())
                .append(" | Status: ").append(inc.getStatus())
                .append(" | Team: ").append(teamId)
                .append(" | Outcome: ").append(outcome)
                .append("\n");
    }

    private void writeReport(String text) throws DataFileException {
        Path path = Paths.get(reportPath);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            Files.writeString(path, text);
        } catch (IOException e) {
            throw new DataFileException("Could not write report to " + reportPath, e);
        }
    }
}