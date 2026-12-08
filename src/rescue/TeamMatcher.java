package rescue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public class TeamMatcher {

    public List<RescueTeam> findSuitableTeams(RescueIncident incident, List<RescueTeam> teams) {
        List<RescueTeam> suitable = new ArrayList<>();
        for (RescueTeam team : teams) {
            if (isSuitable(team, incident)) {
                suitable.add(team);
            }
        }
        rank(suitable, incident);
        return suitable;
    }

    private boolean isSuitable(RescueTeam team, RescueIncident incident) {
        if (!team.isAvailable()) {
            return false;
        }
        if (!team.canHandle(incident.getAnimal().getType())) {
            return false;
        }
        if (!team.getMissingSkills(incident.getRequiredSkills()).isEmpty()) {
            return false;
        }
        if (!team.getMissingEquipment(incident.getRequiredEquipment()).isEmpty()) {
            return false;
        }
        return true;
    }

    private void rank(List<RescueTeam> teams, RescueIncident incident) {
        Area incidentArea = incident.getLocation().getArea();
        Collections.sort(teams, new Comparator<RescueTeam>() {
            @Override
            public int compare(RescueTeam t1, RescueTeam t2) {
                boolean t1SameArea = (t1.getBaseArea() == incidentArea);
                boolean t2SameArea = (t2.getBaseArea() == incidentArea);
                if (t1SameArea && !t2SameArea) {
                    return -1;
                }
                if (!t1SameArea && t2SameArea) {
                    return 1;
                }

                int count1 = t1.getActiveIncidentCount();
                int count2 = t2.getActiveIncidentCount();
                if (count1 != count2) {
                    return Integer.compare(count1, count2);
                }

                return t1.getTeamId().compareTo(t2.getTeamId());
            }
        });
    }

    public void checkTeam(RescueTeam team, RescueIncident incident) throws AssignmentException {
        if (!team.isAvailable()) {
            throw new TeamUnavailableException(
                    "Team " + team.getTeamId() + " is unavailable.");
        }
        if (!team.canHandle(incident.getAnimal().getType())) {
            throw new TeamNotSuitableException(
                    "Team " + team.getTeamId() + " does not handle "
                            + incident.getAnimal().getType() + ".");
        }
        Set<RescueSkill> missingSkills = team.getMissingSkills(incident.getRequiredSkills());
        if (!missingSkills.isEmpty()) {
            throw new TeamNotSuitableException(
                    "Team " + team.getTeamId() + " is missing required skills: " + missingSkills);
        }
        Set<Equipment> missingEquip = team.getMissingEquipment(incident.getRequiredEquipment());
        if (!missingEquip.isEmpty()) {
            throw new MissingEquipmentException(
                    "Team " + team.getTeamId() + " is missing required equipment: " + missingEquip);
        }
    }
}