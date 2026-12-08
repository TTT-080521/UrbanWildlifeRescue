package rescue;

public class TeamMember {
    private final String name;

    public TeamMember(String name) throws InvalidTeamException {
        if (name == null) {
            throw new InvalidTeamException("Team member name is missing.");
        }
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            throw new InvalidTeamException("Team member name is blank.");
        }
        if (trimmed.contains(",")) {
            throw new InvalidTeamException(
                    "Team member name must not contain a comma (it would break the CSV row).");
        }
        if (trimmed.contains(";")) {
            throw new InvalidTeamException(
                    "Team member name must not contain a semicolon (members are separated by ';').");
        }
        this.name = trimmed;
    }

    public String getName() {
        return name;
    }

}
