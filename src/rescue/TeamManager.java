package rescue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TeamManager {
    private List<RescueTeam> teams;
    private TeamFileManager fileManager;

    public TeamManager(String dataFolder) {
        this.teams = new ArrayList<>();
        this.fileManager = new TeamFileManager(dataFolder + "/teams.csv");
    }

    public List<String> loadTeams() throws DataFileException {
        this.teams = fileManager.loadTeams();
        return fileManager.getWarnings();
    }

    public void registerTeam(RescueTeam team) throws InvalidTeamException, DataFileException {
        if (isTeamIdUsed(team.getTeamId())) {
            throw new InvalidTeamException("Team ID " + team.getTeamId() + " is already in use.");
        }

        List<RescueTeam> newList = new ArrayList<>(teams);
        newList.add(team);

        fileManager.saveTeams(newList);
        this.teams.add(team);
    }

    public RescueTeam findTeam(String teamId) throws InvalidTeamException {
        String wanted = (teamId == null) ? "" : teamId.trim().toUpperCase();
        for (RescueTeam t : teams) {
            if (t.getTeamId().equals(wanted)) {
                return t;
            }
        }
        throw new InvalidTeamException("Team not found: " + teamId);
    }

    public List<RescueTeam> getTeams() {
        return Collections.unmodifiableList(new ArrayList<>(teams));
    }

    public TeamStatus setAvailability(String teamId, boolean onDuty) throws InvalidTeamException, DataFileException {
        RescueTeam team = findTeam(teamId);
        boolean previous = team.isOnDuty();

        team.setOnDuty(onDuty);

        try {
            fileManager.saveTeams(teams);
        } catch (DataFileException e) {
            team.setOnDuty(previous);
            throw e;
        }

        return team.getStatus();
    }

    private boolean isTeamIdUsed(String teamId) {
        String wanted = teamId.trim().toUpperCase();
        for (RescueTeam t : teams) {
            if (t.getTeamId().equals(wanted)) {
                return true;
            }
        }
        return false;
    }
}