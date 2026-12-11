package rescue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class    AssignmentManager {
    private IncidentManager incidentManager;
    private TeamManager teamManager;
    private TeamMatcher matcher;

    public AssignmentManager(IncidentManager incidentManager, TeamManager teamManager) {
        this.incidentManager = incidentManager;
        this.teamManager = teamManager;
        this.matcher = new TeamMatcher();
    }

    public List<RescueTeam> getSuggestions(String incidentId)
            throws InvalidIncidentException, InvalidStatusChangeException {
        RescueIncident i = incidentManager.findIncident(incidentId);
        if (i.getStatus() != IncidentStatus.PENDING_ASSIGNMENT) {
            throw new InvalidStatusChangeException(
                    "Cannot get suggestions: incident is " + i.getStatus());
        }
        return searchTeams(i);
    }

    public List<RescueTeam> searchTeams(RescueIncident incident) {
        return matcher.findSuitableTeams(incident, teamManager.getTeams());
    }

    public Map<RescueIncident, List<RescueTeam>> searchAllPending() {
        Map<RescueIncident, List<RescueTeam>> resultMap = new LinkedHashMap<>();
        List<RescueIncident> pending = incidentManager.getPendingIncidents();

        if (pending.isEmpty()) {
            return resultMap;
        }

        List<TeamSearchTask> tasks = new ArrayList<>();
        List<Thread> threads = new ArrayList<>();

        for (RescueIncident inc : pending) {
            TeamSearchTask task = new TeamSearchTask(inc, this);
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
            }
        }

        for (TeamSearchTask task : tasks) {
            resultMap.put(task.getIncident(), task.getSuitableTeams());
        }

        return resultMap;
    }

    public void assignTeam(String incidentId, String teamId)
            throws InvalidIncidentException, InvalidTeamException,
            InvalidStatusChangeException, AssignmentException, DataFileException {
        RescueIncident i = incidentManager.findIncident(incidentId);
        RescueTeam t = teamManager.findTeam(teamId);

        matcher.checkTeam(t, i);

        i.assignTo(t);
        t.addIncident(i);

        try {
            incidentManager.saveAll();
        } catch (DataFileException e) {
            i.restoreState(IncidentStatus.PENDING_ASSIGNMENT, null, null);
            t.removeIncident(i);
            throw e;
        }
    }
}