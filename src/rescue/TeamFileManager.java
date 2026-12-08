package rescue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class TeamFileManager extends CsvFileManager {

    public TeamFileManager(String filePath) {
        super(filePath);
    }

    @Override
    protected String getHeader() {
        return "teamId,members,animalTypes,skills,equipment,baseArea,onDuty,maxIncidents";
    }

    public List<RescueTeam> loadTeams() throws DataFileException {
        List<String> rows = readRows();
        List<RescueTeam> teams = new ArrayList<>();
        Set<String> seenIds = new HashSet<>();

        for (int i = 0; i < rows.size(); i++) {
            int lineNumber = i + 2;
            String row = rows.get(i);
            if (row.trim().isEmpty()) {
                continue;
            }
            try {
                RescueTeam team = parseTeam(lineNumber, row, seenIds);
                teams.add(team);
            } catch (InvalidCsvDataException e) {
                boolean saved = saveRejectedRow(lineNumber, row, e.getMessage());
                if (!saved) {
                    throw new DataFileException("Stopped: could not add invalid row to rejected.csv.");
                }
                warnings.add("Rejected row " + lineNumber + ": " + e.getMessage());
            }
        }
        return teams;
    }

    public void saveTeams(List<RescueTeam> teams) throws DataFileException {
        List<String> rows = new ArrayList<>();
        for (RescueTeam team : teams) {
            rows.add(toRow(team));
        }
        writeRows(rows);
    }

    private RescueTeam parseTeam(int lineNumber, String row, Set<String> seenIds) throws InvalidCsvDataException {
        try {
            String[] cells = row.split(",", -1);
            if (cells.length != 8) {
                throw new IllegalArgumentException("Expected 8 columns, found " + cells.length);
            }

            String teamId = cells[0].trim();
            if (seenIds.contains(teamId)) {
                throw new IllegalArgumentException("Duplicate team ID: " + teamId);
            }
            seenIds.add(teamId);

            List<TeamMember> members = new ArrayList<>();
            for (String name : splitList(cells[1])) {
                members.add(new TeamMember(name));
            }

            Set<AnimalType> types = EnumSet.noneOf(AnimalType.class);
            for (String type : splitList(cells[2])) {
                types.add(AnimalType.fromText(type));
            }

            Set<RescueSkill> skills = EnumSet.noneOf(RescueSkill.class);
            for (String skill : splitList(cells[3])) {
                skills.add(RescueSkill.fromText(skill));
            }

            Set<Equipment> equipment = EnumSet.noneOf(Equipment.class);
            for (String eq : splitList(cells[4])) {
                equipment.add(Equipment.fromText(eq));
            }

            Area baseArea = Area.fromText(cells[5]);
            boolean onDuty = Boolean.parseBoolean(cells[6].trim());
            int maxIncidents = Integer.parseInt(cells[7].trim());

            return new RescueTeam(teamId, members, types, skills, equipment, baseArea, onDuty, maxIncidents);

        } catch (Exception e) {
            String fileName = "teams.csv";
            throw new InvalidCsvDataException(fileName, lineNumber, e.getMessage());
        }
    }

    private String toRow(RescueTeam team) {
        StringBuilder sb = new StringBuilder();
        sb.append(team.getTeamId()).append(",");

        List<String> memberNames = new ArrayList<>();
        for (TeamMember m : team.getMembers()) {
            memberNames.add(m.getName());
        }
        sb.append(joinList(memberNames)).append(",");

        sb.append(joinList(team.getAnimalTypes())).append(",");
        sb.append(joinList(team.getSkills())).append(",");
        sb.append(joinList(team.getEquipment())).append(",");

        sb.append(team.getBaseArea().name()).append(",");
        sb.append(team.isOnDuty()).append(",");
        sb.append(team.getMaxSimultaneousIncidents());

        return sb.toString();
    }
}