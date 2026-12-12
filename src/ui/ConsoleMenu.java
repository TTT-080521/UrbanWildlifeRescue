package ui;

import rescue.AssignmentException;
import rescue.InvalidTeamException;
import rescue.RescueSkill;
import rescue.TeamMember;
import java.time.Duration;
import java.util.Map;
import rescue.AnimalCondition;
import rescue.AnimalType;
import rescue.Area;
import rescue.Equipment;
import rescue.LocationType;
import java.util.EnumSet;
import java.util.Set;
import rescue.AssignmentManager;
import rescue.IncidentManager;
import rescue.IncidentStatus;
import rescue.RescueIncident;
import rescue.RescueSystemException;
import rescue.RescueTeam;
import rescue.TeamManager;
import rescue.TeamStatus;
import rescue.UserRole;
import java.util.ArrayList;
import java.util.List;
import rescue.InvalidIncidentException;
import rescue.InvalidStatusChangeException;
import rescue.ContactDetails;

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


    private void reportIncident() throws RescueSystemException {
        System.out.println("\n--- REPORT INCIDENT ---");

        String[] animalTypes = new String[AnimalType.values().length];
        for (int i = 0; i < AnimalType.values().length; i++) animalTypes[i] = AnimalType.values()[i].name();
        AnimalType type = AnimalType.values()[input.readChoice("Animal type: ", animalTypes)];

        String species = input.readOptionalText("Species (optional): ");

        String[] conditions = new String[AnimalCondition.values().length];
        for (int i = 0; i < AnimalCondition.values().length; i++) conditions[i] = AnimalCondition.values()[i].name();
        AnimalCondition condition = AnimalCondition.values()[input.readChoice("Condition: ", conditions)];

        int count = input.readInt("Number of animals (1-200): ", 1, 200);

        boolean danger = input.readYesNo("Immediate danger?");

        String[] areas = new String[Area.values().length];
        for (int i = 0; i < Area.values().length; i++) areas[i] = Area.values()[i].name();
        Area area = Area.values()[input.readChoice("Area: ", areas)];

        String[] locTypes = new String[LocationType.values().length];
        for (int i = 0; i < LocationType.values().length; i++) locTypes[i] = LocationType.values()[i].name();
        LocationType locType = LocationType.values()[input.readChoice("Location type: ", locTypes)];

        String locDesc = input.readText("Location description: ");

        String[] equipments = new String[Equipment.values().length];
        for (int i = 0; i < Equipment.values().length; i++) equipments[i] = Equipment.values()[i].name();
        List<Integer> eqIndices = input.readChoices("Special requirements (equipment): ", equipments);
        Set<Equipment> equipment = EnumSet.noneOf(Equipment.class);
        for (int idx : eqIndices) equipment.add(Equipment.values()[idx]);

        String repName = input.readText("Reporter name: ");
        String repPhone = readPhone(repName);

        RescueIncident incident = new RescueIncident(
                java.time.LocalDateTime.now(), type, species, condition, count, danger,
                locDesc, area, locType, equipment, repName, repPhone
        );

        String id = incidentManager.reportIncident(incident);
        System.out.println("\nIncident reported successfully!");
        System.out.println("ID: " + id + " | Priority: " + incident.getPriorityLevel());

    }

    public String readPhone(String reporterName) {
        while (true) {
            String phone = input.readText("Reporter phone (10 digits): ");
            try {
                new ContactDetails(reporterName, phone);
                return phone;
            } catch (InvalidIncidentException e) {
                showError(e);
            }
        }
    }

    private void importReports() throws RescueSystemException {
        System.out.println("\n--- IMPORT INCIDENT REPORTS ---");
        List<String> results = incidentManager.importReports();
        for (String res : results) {
            System.out.println(res);
        }
    }
    private void viewIncident() throws RescueSystemException {
        System.out.println("\n--- VIEW INCIDENT ---");
        while (true) {
            String id = input.readText("Enter Incident ID (or 0 to go back): ");
            if (id.equals("0")) return;

            try {
                RescueIncident inc = incidentManager.findIncident(id);
                System.out.println("\n--- Incident Details ---");
                System.out.println("ID: " + inc.getIncidentId());
                System.out.println("Reported At: " + inc.getReportedAt());
                System.out.println("Animal: " + inc.getAnimal().getType() + " (Species: " + inc.getAnimal().getSpecies() + ")");
                System.out.println("Condition: " + inc.getCondition());
                System.out.println("Number of Animals: " + inc.getAnimalCount());
                System.out.println("Immediate Danger: " + (inc.isImmediateDanger() ? "Yes" : "No"));
                System.out.println("Location: " + inc.getLocation().getDescription() + ", "
                        + inc.getLocation().getArea() + " (" + inc.getLocation().getType() + ")");
                System.out.println("Priority: " + inc.getPriorityLevel() + " (Score: " + inc.getPriorityScore() + ")");
                System.out.println("Status: " + inc.getStatus());
                System.out.println("Team: " + (inc.getAssignedTeam() != null ? inc.getAssignedTeam().getTeamId() : "None"));

                System.out.println("Handling Advice: " + inc.getAnimal().getHandlingAdvice());

                if (inc.getOutcome() != null) {
                    System.out.println("Outcome: " + inc.getOutcome());
                }
                return;
            } catch (RescueSystemException e) {
                showError(e);
            }
        }
    }
    private String readNewTeamId() {
        while (true) {
            String id = input.readText("Team ID (e.g. T01, or 0 to go back): ").toUpperCase();
            if (id.equals("0")) {
                return null;
            }
            
            if (!id.matches("T\\d\\d") || id.equals("T00")) {
                System.out.println("  Team ID must be T01-T99.");
                continue;
            }
            try {
                teamManager.findTeam(id);
                System.out.println("  Team ID " + id + " is already in use.");
            } catch (InvalidTeamException e) {
                return id;
            }
        }
    }
    private void registerTeam() throws RescueSystemException {
        System.out.println("\n--- REGISTER RESCUE TEAM ---");
        String teamId = readNewTeamId();
        if (teamId == null) return;

        List<TeamMember> members = new ArrayList<>();
        while (true) {
            String name = input.readText("Member name (or 0 to finish): ");
            if (name.equals("0")) {
                if (members.isEmpty()) {
                    System.out.println("  A team must have at least one member.");
                    continue;
                }
                break;
            }
            try {
                members.add(new TeamMember(name));
            } catch (InvalidTeamException e) {
                showError(e);
            }
        }


        String[] typesStr = new String[AnimalType.values().length];
        for (int i = 0; i < AnimalType.values().length; i++) typesStr[i] = AnimalType.values()[i].name();
        List<Integer> typeIndices = input.readChoices("Animal types: ", typesStr);
        while (typeIndices.isEmpty()) {
            System.out.println("  A team must handle at least one animal type.");
            typeIndices = input.readChoices("Animal types: ", typesStr);
        }
        Set<AnimalType> animalTypes = EnumSet.noneOf(AnimalType.class);
        for (int idx : typeIndices) animalTypes.add(AnimalType.values()[idx]);

        String[] skillsStr = new String[RescueSkill.values().length];
        for (int i = 0; i < RescueSkill.values().length; i++) skillsStr[i] = RescueSkill.values()[i].name();
        List<Integer> skillIndices = input.readChoices("Skills: ", skillsStr);
        Set<RescueSkill> skills = EnumSet.noneOf(RescueSkill.class);
        for (int idx : skillIndices) skills.add(RescueSkill.values()[idx]);

        String[] equipStr = new String[Equipment.values().length];
        for (int i = 0; i < Equipment.values().length; i++) equipStr[i] = Equipment.values()[i].name();
        List<Integer> equipIndices = input.readChoices("Equipment: ", equipStr);
        Set<Equipment> equipment = EnumSet.noneOf(Equipment.class);
        for (int idx : equipIndices) equipment.add(Equipment.values()[idx]);

        String[] areasStr = new String[Area.values().length];
        for (int i = 0; i < Area.values().length; i++) areasStr[i] = Area.values()[i].name();
        Area baseArea = Area.values()[input.readChoice("Base area: ", areasStr)];

        boolean onDuty = input.readYesNo("On duty?");
        int maxIncidents = input.readInt("Max simultaneous incidents (1-5): ", 1, 5);

        RescueTeam team = new RescueTeam(teamId, members, animalTypes, skills, equipment, baseArea, onDuty, maxIncidents);
        teamManager.registerTeam(team);
        System.out.println("Team registered successfully.");
    }
    private void setTeamAvailability() throws RescueSystemException {
        System.out.println("\n--- SET TEAM AVAILABILITY ---");
        List<RescueTeam> teams = teamManager.getTeams();
        if (teams.isEmpty()) {
            System.out.println("No teams registered.");
            return;
        }

        for (RescueTeam t : teams) {
            System.out.println(t.getTeamId() + " - " + t.getStatus());
        }

        String id = input.readText("Enter Team ID (or 0 to go back): ");
        if (id.equals("0")) return;

        boolean onDuty = input.readYesNo("Set on duty?");
        TeamStatus status = teamManager.setAvailability(id, onDuty);
        System.out.println("Team " + id + " is now " + status);
    }
    private void reviewPendingIncidents() throws RescueSystemException {
        System.out.println("\n--- REVIEW PENDING INCIDENTS ---");
        Map<RescueIncident, List<RescueTeam>> results = assignmentManager.searchAllPending();

        if (results.isEmpty()) {
            System.out.println("None pending.");
            return;
        }

        for (Map.Entry<RescueIncident, List<RescueTeam>> entry : results.entrySet()) {
            RescueIncident inc = entry.getKey();
            List<RescueTeam> suitable = entry.getValue();
            long mins = Duration.between(inc.getReportedAt(), java.time.LocalDateTime.now()).toMinutes();
            String teamList = "none";
            if (!suitable.isEmpty()) {
                teamList = "";
                for (RescueTeam t : suitable) {
                    if (!teamList.isEmpty()) {
                        teamList += ", ";
                    }
                    teamList += t.getTeamId();
                }
            }
            System.out.println(inc.getIncidentId() + " | " + inc.getPriorityLevel() + " | Waiting: " + mins
                    + " mins | Suitable teams: " + suitable.size() + " (" + teamList + ")");
        }
    }
    private void assignTeam() throws RescueSystemException {
        System.out.println("\n--- ASSIGN RESCUE TEAM ---");
        while (true) {
            String id = input.readText("Enter Incident ID (or 0 to go back): ");
            if (id.equals("0")) return;

            List<RescueTeam> suggestions = assignmentManager.getSuggestions(id);
            if (suggestions.isEmpty()) {
                System.out.println("No suitable teams found for this incident.");
                return; // Stays Pending Assignment
            }

            System.out.println("Suggested teams:");
            for (RescueTeam t : suggestions) {
                System.out.println("- " + t.getTeamId());
            }

            while (true) {
                String teamId = input.readText("Enter chosen Team ID (or 0 to go back): ");
                if (teamId.equals("0")) return;

                try {
                    assignmentManager.assignTeam(id, teamId);
                    System.out.println("Successfully assigned " + teamId + " to " + id);
                    return; // Success, exit method
                } catch (AssignmentException e) {
                    // Alt 6a: explains why and loops back to step 4
                    showError(e);
                } catch (RescueSystemException e) {
                    // Other errors (e.g. invalid ID, file save error) end the method
                    showError(e);
                    return;
                }
            }
        }
    }
    private void updateStatus() throws RescueSystemException {
        System.out.println("\n--- UPDATE INCIDENT STATUS ---");
        while (true) {
            String id = input.readText("Enter Incident ID (or 0 to go back): ");
            if (id.equals("0")) return;

            RescueIncident inc;
            try {
                inc = incidentManager.findIncident(id);
            } catch (RescueSystemException e) {
                showError(e);
                continue; // Alt 2a: back to step 1
            }

            List<IncidentStatus> allowed = inc.getAllowedStatuses(currentRole, currentTeamId);
            if (allowed.isEmpty()) {
                System.out.println("No status changes allowed for you on this incident.");
                return; // Alt 2b: explain and end
            }

            String[] options = new String[allowed.size()];
            for (int i = 0; i < allowed.size(); i++) {
                options[i] = allowed.get(i).name();
            }

            int choice = input.readChoice("Choose new status: ", options);
            IncidentStatus newStatus = allowed.get(choice);

            try {
                incidentManager.updateStatus(id, newStatus, currentRole, currentTeamId);
                System.out.println("Status updated to " + newStatus);
                return; // Success
            } catch (RescueSystemException e) {
                showError(e); // Alt 5a: put back and report
                return;
            }
        }
    }
    private void recordOutcome() throws RescueSystemException {
        System.out.println("\n--- RECORD RESCUE OUTCOME ---");
        while (true) {
            String id = input.readText("Enter Incident ID (or 0 to go back): ");
            if (id.equals("0")) return;

            // readText guarantees the outcome is not empty (UC11 alt 4a)
            String outcome = input.readText("Enter rescue outcome: ");

            try {
                incidentManager.recordOutcome(id, currentTeamId, outcome);
                System.out.println("Outcome recorded. Incident marked COMPLETED.");
                return; // Success
            } catch (InvalidStatusChangeException e) {
                showError(e);
                return; // Alt 5b: not this team's incident or not in progress, explain and end
            } catch (InvalidIncidentException e) {
                showError(e);
                return; // Alt 5a: not found or invalid outcome, end
            } catch (RescueSystemException e) {
                showError(e); // Alt 6a: save failed, put back and report
                return;
            }
        }
    }
    private void generateReport() throws RescueSystemException {
        System.out.println("\n--- GENERATE RESCUE REPORT ---");
        List<RescueIncident> incidents = incidentManager.getAllIncidents();
        String path = reportGenerator.generateReport(incidents);
        System.out.println("Report saved successfully to: " + path);
    }
}
