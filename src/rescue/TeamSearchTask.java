package rescue;

import java.util.ArrayList;
import java.util.List;

public class TeamSearchTask implements Runnable {

    private RescueIncident incident;
    private AssignmentManager assignmentManager;
    private List<RescueTeam> suitableTeams;

    public TeamSearchTask(RescueIncident incident, AssignmentManager assignmentManager) {
        this.incident = incident;
        this.assignmentManager = assignmentManager;
        this.suitableTeams = new ArrayList<>();
    }

    @Override
    public void run() {
        this.suitableTeams = assignmentManager.searchTeams(incident);
    }

    public RescueIncident getIncident() {
        return incident;
    }

    public List<RescueTeam> getSuitableTeams() {
        return suitableTeams;
    }
}