package ui;

import rescue.AssignmentManager;
import rescue.IncidentManager;
import rescue.RescueSystemException;
import rescue.TeamManager;
import rescue.UserRole;

public class ConsoleMenu {
    private InputReader input;
    private IncidentManager incidentManager;
    private TeamManager teamManager;
    private AssignmentManager assignmentManager;
    private RescueReportGenerator reportGenerator;

    private UserRole currentRole;
    private String currentTeamId;

    public ConsoleMenu(IncidentManager incidentManager, TeamManager teamManager,
                       AssignmentManager assignmentManager, RescueReportGenerator reportGenerator) {
        this.input = new InputReader();
        this.incidentManager = incidentManager;
        this.teamManager = teamManager;
        this.assignmentManager = assignmentManager;
        this.reportGenerator = reportGenerator;
        this.currentRole = null;
        this.currentTeamId = null;
    }

    public void start() {
        while (true) {
            chooseRole();
            if (currentRole == null) {
                System.out.println("Goodbye!");
                break;
            }

            if (currentRole == UserRole.REPORTER) {
                showReporterMenu();
            } else if (currentRole == UserRole.COORDINATOR) {
                showCoordinatorMenu();
            } else if (currentRole == UserRole.RESCUE_TEAM) {
                showTeamMenu();
            }

            currentRole = null;
            currentTeamId = null;
        }
    }

    private void chooseRole() {
        System.out.println("\n--- URBAN WILDLIFE RESCUE ---");
        System.out.println("1. Reporter");
        System.out.println("2. Rescue Coordinator");
        System.out.println("3. Rescue Team");
        System.out.println("0. Exit");

        int choice = input.readInt("Choose your role: ", 0, 3);
        if (choice == 0) {
            currentRole = null;
            return;
        }

        if (choice == 1) {
            currentRole = UserRole.REPORTER;
        } else if (choice == 2) {
            currentRole = UserRole.COORDINATOR;
        } else if (choice == 3) {
            while (true) {
                String id = input.readText("Enter your Team ID (or 0 to go back): ");
                if (id.equals("0")) {
                    currentRole = null;
                    return;
                }
                try {
                    teamManager.findTeam(id);
                    currentRole = UserRole.RESCUE_TEAM;
                    currentTeamId = id;
                    break;
                } catch (RescueSystemException e) {
                    showError(e);
                }
            }
        }
    }

    private void showError(RescueSystemException e) {
        System.out.println("\nERROR: " + e.getMessage());
    }

    private void showReporterMenu() {
        while (true) {
            System.out.println("\n--- REPORTER MENU ---");
            System.out.println("1. Report Incident");
            System.out.println("2. View Incident");
            System.out.println("0. Logout");

            int choice = input.readInt("Choose an option: ", 0, 2);
            if (choice == 0) return;

            try {
                if (choice == 1) reportIncident();
                else if (choice == 2) viewIncident();
            } catch (RescueSystemException e) {
                showError(e);
            }
        }
    }

    private void showCoordinatorMenu() {
        while (true) {
            System.out.println("\n--- COORDINATOR MENU ---");
            System.out.println("1. Report Incident");
            System.out.println("2. View Incident");
            System.out.println("3. Import Incident Reports");
            System.out.println("4. Register Rescue Team");
            System.out.println("5. Set Team Availability");
            System.out.println("6. Review Pending Incidents");
            System.out.println("7. Assign Rescue Team");
            System.out.println("8. Update Incident Status");
            System.out.println("9. Generate Rescue Report");
            System.out.println("0. Logout");

            int choice = input.readInt("Choose an option: ", 0, 9);
            if (choice == 0) return;

            try {
                if (choice == 1) reportIncident();
                else if (choice == 2) viewIncident();
                else if (choice == 3) importReports();
                else if (choice == 4) registerTeam();
                else if (choice == 5) setTeamAvailability();
                else if (choice == 6) reviewPendingIncidents();
                else if (choice == 7) assignTeam();
                else if (choice == 8) updateStatus();
                else if (choice == 9) generateReport();
            } catch (RescueSystemException e) {
                showError(e);
            }
        }
    }

    private void showTeamMenu() {
        while (true) {
            System.out.println("\n--- RESCUE TEAM MENU (" + currentTeamId + ") ---");
            System.out.println("1. View Incident");
            System.out.println("2. Update Incident Status");
            System.out.println("3. Record Rescue Outcome");
            System.out.println("0. Logout");

            int choice = input.readInt("Choose an option: ", 0, 3);
            if (choice == 0) return;

            try {
                if (choice == 1) viewIncident();
                else if (choice == 2) updateStatus();
                else if (choice == 3) recordOutcome();
            } catch (RescueSystemException e) {
                showError(e);
            }
        }
    }

    private void reportIncident() throws RescueSystemException { System.out.println("[Stub]"); }
    private void importReports() throws RescueSystemException { System.out.println("[Stub]"); }
    private void viewIncident() throws RescueSystemException { System.out.println("[Stub]"); }
    private void registerTeam() throws RescueSystemException { System.out.println("[Stub]"); }
    private void setTeamAvailability() throws RescueSystemException { System.out.println("[Stub]"); }
    private void reviewPendingIncidents() throws RescueSystemException { System.out.println("[Stub]"); }
    private void assignTeam() throws RescueSystemException { System.out.println("[Stub]"); }
    private void updateStatus() throws RescueSystemException { System.out.println("[Stub]"); }
    private void recordOutcome() throws RescueSystemException { System.out.println("[Stub]"); }
    private void generateReport() throws RescueSystemException { System.out.println("[Stub]"); }
}