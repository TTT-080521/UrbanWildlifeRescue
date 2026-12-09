package ui;

import rescue.AssignmentManager;
import rescue.DataFileException;
import rescue.IncidentManager;
import rescue.TeamManager;
import java.io.File;
import java.util.List;

public class RescueSystemApp {

    public static void main(String[] args) {
        TeamManager teamManager = new TeamManager("data");
        IncidentManager incidentManager = new IncidentManager("data");
        AssignmentManager assignmentManager = new AssignmentManager(incidentManager, teamManager);
        RescueReportGenerator reportGenerator = new RescueReportGenerator("data/rescue_report.txt");

        System.out.println("Starting Urban Wildlife Rescue Coordination System...");

        if (loadData(teamManager, incidentManager)) {
            ConsoleMenu menu = new ConsoleMenu(incidentManager, teamManager, assignmentManager, reportGenerator);
            menu.start();
        } else {
            System.out.println("System stopped due to load errors.");
        }
    }

    private static boolean loadData(TeamManager teamManager, IncidentManager incidentManager) {
        File teamsFile = new File("data/teams.csv");
        File incidentsFile = new File("data/incidents.csv");

        if (!teamsFile.exists() && incidentsFile.exists()) {
            System.out.println("ERROR: data/teams.csv is missing but data/incidents.csv exists.");
            return false;
        }

        try {
            List<String> teamWarnings = teamManager.loadTeams();
            for (String warning : teamWarnings) {
                System.out.println(warning);
            }

            List<String> incidentWarnings = incidentManager.loadIncidents(teamManager.getTeams());
            for (String warning : incidentWarnings) {
                System.out.println(warning);
            }

            System.out.println("Data loaded successfully.");
            return true;

        } catch (DataFileException e) {
            System.out.println("FATAL ERROR: Could not load data.");
            System.out.println(e.getMessage());
            return false;
        }
    }
}