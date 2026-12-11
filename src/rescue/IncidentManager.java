package rescue;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.Comparator;

public class IncidentManager {
    private List<RescueIncident> incidents;
    private int nextIdNumber;
    private IncidentFileManager fileManager;
    private IncomingReportFileManager reportFile;
    private PriorityCalculator calculator;

    public IncidentManager(String dataFolder) {
        this.incidents = new ArrayList<>();
        this.nextIdNumber = 1;
        this.fileManager = new IncidentFileManager(dataFolder + "/incidents.csv");
        this.reportFile = new IncomingReportFileManager(dataFolder + "/incoming_reports.csv");
        this.calculator = new PriorityCalculator();
    }

    public List<String> loadIncidents(List<RescueTeam> teams) throws DataFileException {
        this.incidents = fileManager.loadIncidents(teams);
        for (RescueIncident incident : incidents) {
            calculator.assess(incident);
        }
        this.nextIdNumber = fileManager.getHighestIdNumber() + 1;
        return fileManager.getWarnings();
    }

    public String reportIncident(RescueIncident incident) throws DataFileException {
        calculator.assess(incident);
        return addNewIncident(incident);
    }

    synchronized String addNewIncident(RescueIncident incident) throws DataFileException {
        String id = generateNextId();
        incident.assignId(id);

        List<RescueIncident> temp = new ArrayList<>(incidents);
        temp.add(incident);
        fileManager.saveIncidents(temp);

        this.incidents.add(incident);
        this.nextIdNumber++;

        return id;
    }

    private String generateNextId() {
        return String.format("INC-%04d", nextIdNumber);
    }

    public List<String> importReports() throws DataFileException {
        List<String> rows = reportFile.readReports();
        if (rows.isEmpty()) {
            List<String> empty = new ArrayList<>();
            empty.add("No reports waiting.");
            return empty;
        }

        reportFile.clearReports();

        List<IncomingReportTask> tasks = new ArrayList<>();
        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < rows.size(); i++) {
            String row = rows.get(i);
            if (row.trim().isEmpty()) {
                continue;
            }
            IncomingReportTask task = new IncomingReportTask(i + 2, row, this);
            tasks.add(task);
            Thread t = new Thread(task);
            threads.add(t);
            t.start();
        }

        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new DataFileException("Import was interrupted.");
            }
        }

        List<String> results = new ArrayList<>();
        List<String> rejectedRows = new ArrayList<>();

        for (IncomingReportTask task : tasks) {
            if (task.isAccepted()) {
                results.add("Imported: " + task.getResult());
            } else {
                results.add("Rejected: " + task.getResult());
                boolean saved = reportFile.saveRejectedRow(0, task.getRow(), task.getResult());
                if (!saved) {
                    rejectedRows.add(task.getRow());
                }
            }
        }

        if (!rejectedRows.isEmpty()) {
            results.add("WARNING: Could not save some rejections to rejected.csv.");
            try {
                reportFile.putBackReports(rejectedRows);
            } catch (DataFileException e) {
                results.add("CRITICAL: Could not put rejected rows back in the waiting list.");
                for (String r : rejectedRows) {
                    results.add("Lost report: " + r);
                }
            }
        }

        return results;
    }

    String importReport(int lineNumber, String row) throws RescueSystemException {
        RescueIncident incident = reportFile.parseReport(lineNumber, row);
        calculator.assess(incident);
        return addNewIncident(incident);
    }

    public RescueIncident findIncident(String incidentId) throws InvalidIncidentException {
        for (RescueIncident inc : incidents) {
            if (inc.getIncidentId() != null && inc.getIncidentId().equals(incidentId)) {
                return inc;
            }
        }
        throw new InvalidIncidentException("Incident not found: " + incidentId);
    }

    public List<RescueIncident> getAllIncidents() {
        return Collections.unmodifiableList(new ArrayList<>(incidents));
    }

    public List<RescueIncident> getPendingIncidents() {
        List<RescueIncident> pending = new ArrayList<>();
        for (RescueIncident inc : incidents) {
            if (inc.getStatus() == IncidentStatus.PENDING_ASSIGNMENT) {
                pending.add(inc);
            }
        }

        Collections.sort(pending, new Comparator<RescueIncident>() {
            @Override
            public int compare(RescueIncident i1, RescueIncident i2) {
                int levelCompare = i1.getPriorityLevel().compareTo(i2.getPriorityLevel());
                if (levelCompare != 0) {
                    return levelCompare;
                }
                int timeCompare = i1.getReportedAt().compareTo(i2.getReportedAt());
                if (timeCompare != 0) {
                    return timeCompare;
                }
                return i1.getIncidentId().compareTo(i2.getIncidentId());
            }
        });

        return Collections.unmodifiableList(pending);
    }

    synchronized void saveAll() throws DataFileException {
        fileManager.saveIncidents(incidents);
    }

    public void updateStatus(String incidentId, IncidentStatus newStatus, UserRole role, String teamId)
            throws InvalidIncidentException, InvalidStatusChangeException, DataFileException {
        RescueIncident i = findIncident(incidentId);

        List<IncidentStatus> allowed = i.getAllowedStatuses(role, teamId);
        if (!allowed.contains(newStatus)) {
            throw new InvalidStatusChangeException("Action not allowed: " + newStatus);
        }

        IncidentStatus oldStatus = i.getStatus();
        RescueTeam oldTeam = i.getAssignedTeam();
        String oldOutcome = i.getOutcome();


        if (newStatus == IncidentStatus.IN_PROGRESS) {
            i.startRescue();
        } else if (newStatus == IncidentStatus.PENDING_ASSIGNMENT) {
            i.release();
            if (oldTeam != null) {
                oldTeam.removeIncident(i); // Frees the team's capacity
            }
        } else if (newStatus == IncidentStatus.CANCELLED) {
            i.cancel();
            if (oldTeam != null) {
                oldTeam.removeIncident(i);
            }
        }

        try {
            saveAll();
        } catch (DataFileException e) {
            i.restoreState(oldStatus, oldTeam, oldOutcome);
            if (oldTeam != null && (newStatus == IncidentStatus.PENDING_ASSIGNMENT || newStatus == IncidentStatus.CANCELLED)) {
                try {
                    oldTeam.addIncident(i);
                } catch (TeamUnavailableException ex) {
                }
            }
            throw e;
        }
    }

    public void recordOutcome(String incidentId, String teamId, String outcome)
            throws InvalidIncidentException, InvalidStatusChangeException, DataFileException {
        RescueIncident i = findIncident(incidentId);
        RescueTeam t = i.getAssignedTeam();

        if (t == null || !t.getTeamId().equals(teamId)) {
            throw new InvalidStatusChangeException("Not this team's incident.");
        }

        IncidentStatus oldStatus = i.getStatus();
        String oldOutcome = i.getOutcome();

        i.complete(outcome);

        try {
            saveAll();
        } catch (DataFileException e) {
            i.restoreState(oldStatus, t, oldOutcome);
            throw e;
        }
    }
}