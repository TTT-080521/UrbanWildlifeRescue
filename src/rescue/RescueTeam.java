package rescue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RescueTeam {

    private final String teamId;
    private final List<TeamMember> members;
    private final Set<AnimalType> animalTypes;
    private final Set<RescueSkill> skills;
    private final Set<Equipment> equipment;
    private final Area baseArea;
    private boolean onDuty;
    private final int maxSimultaneousIncidents;
    private final List<RescueIncident> incidents;

    public RescueTeam(String teamId, List<TeamMember> members, Set<AnimalType> animalTypes,Set<RescueSkill> skills, Set<Equipment> equipment, Area baseArea,
                      boolean onDuty, int maxSimultaneousIncidents) throws InvalidTeamException {
        if (teamId == null) {
            throw new InvalidTeamException("Team ID is missing.");
        }
        String id = teamId.trim().toUpperCase();
        if (id.length() != 3 || id.charAt(0) != 'T' || id.charAt(1) < '0' || id.charAt(1) > '9' || id.charAt(2) < '0' || id.charAt(2) > '9') {
            throw new InvalidTeamException(
                    "Team ID must be T01-T99 (got \"" + teamId + "\").");
        }
        int idNumber = Integer.parseInt(id.substring(1));
        if (idNumber < 1 || idNumber > 99) {
            throw new InvalidTeamException(
                    "Team ID must be T01-T99 (got \"" + teamId + "\").");
        }

        if (members == null || members.isEmpty()) {
            throw new InvalidTeamException("A team must have at least one member.");
        }

        if (animalTypes == null || animalTypes.isEmpty()) {
            throw new InvalidTeamException("A team must handle at least one animal type.");
        }

        if (baseArea == null) {
            throw new InvalidTeamException("Base area is missing.");
        }

        if (maxSimultaneousIncidents < 1 || maxSimultaneousIncidents > 5) {
            throw new InvalidTeamException(
                    "Max simultaneous incidents must be 1-5 (got "
                            + maxSimultaneousIncidents + ").");
        }

        this.teamId = id;
        this.members = new ArrayList<>(members);
        this.animalTypes = EnumSet.noneOf(AnimalType.class);
        this.animalTypes.addAll(animalTypes);
        this.skills = EnumSet.noneOf(RescueSkill.class);
        if (skills != null) {
            this.skills.addAll(skills);
        }
        this.equipment = EnumSet.noneOf(Equipment.class);
        if (equipment != null) {
            this.equipment.addAll(equipment);
        }
        this.baseArea = baseArea;
        this.onDuty = onDuty;
        this.maxSimultaneousIncidents = maxSimultaneousIncidents;
        this.incidents = new ArrayList<>();
    }

    public TeamStatus getStatus() {
        if (!onDuty) {
            return TeamStatus.UNAVAILABLE;
        }
        if (getActiveIncidentCount() >= maxSimultaneousIncidents) {
            return TeamStatus.ASSIGNED;
        }
        return TeamStatus.AVAILABLE;
    }

    public int getActiveIncidentCount() {
        int count = 0;
        for (RescueIncident incident : incidents) {
            if (incident.isActive()) {
                count++;
            }
        }
        return count;
    }

    public List<RescueIncident> getActiveIncidents() {
        List<RescueIncident> active = new ArrayList<>();
        for (RescueIncident incident : incidents) {
            if (incident.isActive()) {
                active.add(incident);
            }
        }
        return Collections.unmodifiableList(active);
    }

    public boolean isAvailable() {
        return getStatus() == TeamStatus.AVAILABLE;
    }

    public boolean canHandle(AnimalType type) {
        if (type == null) {
            return false;
        }
        return animalTypes.contains(type);
    }

    public Set<RescueSkill> getMissingSkills(Set<RescueSkill> required) {
        Set<RescueSkill> missing = EnumSet.noneOf(RescueSkill.class);
        if (required != null) {
            missing.addAll(required);
        }
        missing.removeAll(skills);
        return Collections.unmodifiableSet(missing);
    }

    public Set<Equipment> getMissingEquipment(Set<Equipment> required) {
        Set<Equipment> missing = EnumSet.noneOf(Equipment.class);
        if (required != null) {
            missing.addAll(required);
        }
        missing.removeAll(equipment);
        return Collections.unmodifiableSet(missing);
    }

    public void setOnDuty(boolean onDuty) throws InvalidTeamException {
        if (!onDuty && getActiveIncidentCount() > 0) {
            throw new InvalidTeamException(
                    "Cannot take team " + teamId + " off duty: it has "
                            + getActiveIncidentCount() + " active incident(s).");
        }
        this.onDuty = onDuty;
    }

    void addIncident(RescueIncident incident) throws TeamUnavailableException {
        if (incident.isActive() && !isAvailable()) {
            throw new TeamUnavailableException(
                    "Team " + teamId + " is not available to take more incidents.");
        }
        incidents.add(incident);
    }

    void removeIncident(RescueIncident incident) {
        incidents.remove(incident);
    }
    public String getTeamId() {
        return teamId;
    }

    public List<TeamMember> getMembers() {
        return Collections.unmodifiableList(new ArrayList<>(members));
    }

    public Set<AnimalType> getAnimalTypes() {
        return Collections.unmodifiableSet(new HashSet<>(animalTypes));
    }

    public Set<RescueSkill> getSkills() {
        return Collections.unmodifiableSet(new HashSet<>(skills));
    }

    public Set<Equipment> getEquipment() {
        return Collections.unmodifiableSet(new HashSet<>(equipment));
    }

    public Area getBaseArea() {
        return baseArea;
    }

    public boolean isOnDuty() {
        return onDuty;
    }

    public int getMaxSimultaneousIncidents() {
        return maxSimultaneousIncidents;
    }



}