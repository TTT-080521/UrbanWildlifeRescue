package rescue;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RescueIncident {

    private final LocalDateTime reportedAt;
    private final Animal animal;
    private final AnimalCondition condition;
    private final int animalCount;
    private final boolean immediateDanger;
    private final Location location;
    private final Set<Equipment> requiredEquipment;
    private final ContactDetails reporter;

    private String incidentId;
    private int priorityScore;
    private PriorityLevel priorityLevel;
    private IncidentStatus status;
    private RescueTeam assignedTeam;
    private String outcome;


    public RescueIncident(LocalDateTime reportedAt, AnimalType animalType, String species,
                          AnimalCondition condition, int animalCount, boolean immediateDanger,
                          String locationDescription, Area area, LocationType locationType,
                          Set<Equipment> requiredEquipment,
                          String reporterName, String reporterPhone)
            throws InvalidIncidentException {
        if (reportedAt == null) {
            throw new InvalidIncidentException("Reported-at time is missing.");
        }
        if (animalType == null) {
            throw new InvalidIncidentException("Animal type is missing.");
        }
        if (condition == null) {
            throw new InvalidIncidentException("Condition is missing.");
        }
        if (animalCount < 1 || animalCount > 200) {
            throw new InvalidIncidentException(
                    "Number of animals must be 1-200 (got " + animalCount + ").");
        }
        if (species != null) {
            String trimmedSpecies = species.trim();
            if (trimmedSpecies.contains(",")) {
                throw new InvalidIncidentException(
                        "Species must not contain a comma (it would break the CSV row).");
            }
            if (trimmedSpecies.contains(";")) {
                throw new InvalidIncidentException("Species must not contain a semicolon.");
            }
        }

        this.reportedAt = reportedAt;
        this.animal = createAnimal(animalType, species);
        this.condition = condition;
        this.animalCount = animalCount;
        this.immediateDanger = immediateDanger;
        this.location = new Location(locationDescription, area, locationType);
        this.requiredEquipment = copyEquipment(requiredEquipment);
        this.reporter = new ContactDetails(reporterName, reporterPhone);

        this.incidentId = null;
        this.priorityScore = 0;
        this.priorityLevel = null;
        this.status = IncidentStatus.PENDING_ASSIGNMENT;
        this.assignedTeam = null;
        this.outcome = null;
    }

    private Animal createAnimal(AnimalType type, String species) throws InvalidIncidentException {
        switch (type) {
            case BIRD:
                return new Bird(species);
            case REPTILE:
                return new Reptile(species);
            case MAMMAL:
                return new Mammal(species);
            default:
                throw new InvalidIncidentException("Unhandled animal type: " + type);
        }
    }

    private Set<Equipment> copyEquipment(Set<Equipment> source) {
        Set<Equipment> copy = EnumSet.noneOf(Equipment.class);
        if (source != null) {
            copy.addAll(source);
        }
        return copy;
    }


    void assignId(String incidentId) {
        if (incidentId == null || incidentId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "assignId requires a non-blank ID (programmer error).");
        }
        this.incidentId = incidentId.trim();
    }

    void setPriority(int score) {
        this.priorityScore = score;
        this.priorityLevel = PriorityLevel.fromScore(score);
    }

    void restoreState(IncidentStatus status, RescueTeam team, String outcome) {
        this.status = status;
        this.assignedTeam = team;
        this.outcome = outcome;
    }


    private boolean canChangeTo(IncidentStatus newStatus) {
        if (newStatus == null) {
            return false;
        }
        switch (this.status) {
            case PENDING_ASSIGNMENT:
                return newStatus == IncidentStatus.ASSIGNED
                        || newStatus == IncidentStatus.CANCELLED;
            case ASSIGNED:
                return newStatus == IncidentStatus.IN_PROGRESS
                        || newStatus == IncidentStatus.PENDING_ASSIGNMENT
                        || newStatus == IncidentStatus.CANCELLED;
            case IN_PROGRESS:
                return newStatus == IncidentStatus.COMPLETED
                        || newStatus == IncidentStatus.PENDING_ASSIGNMENT
                        || newStatus == IncidentStatus.CANCELLED;
            case COMPLETED:
            case CANCELLED:
                return false;
            default:
                return false;
        }
    }

    public List<IncidentStatus> getAllowedStatuses(UserRole role, String teamId) {
        List<IncidentStatus> allowed = new ArrayList<>();
        if (role == null) {
            return allowed;
        }
        if (role == UserRole.COORDINATOR) {
            if (this.status == IncidentStatus.PENDING_ASSIGNMENT) {
                allowed.add(IncidentStatus.CANCELLED);
            } else if (this.status == IncidentStatus.ASSIGNED
                    || this.status == IncidentStatus.IN_PROGRESS) {
                allowed.add(IncidentStatus.PENDING_ASSIGNMENT);
                allowed.add(IncidentStatus.CANCELLED);
            }
        } else if (role == UserRole.RESCUE_TEAM) {
            if (this.status == IncidentStatus.ASSIGNED
                    && this.assignedTeam != null
                    && teamId != null
                    && teamId.equals(this.assignedTeam.getTeamId())) {
                allowed.add(IncidentStatus.IN_PROGRESS);
            }
        }
        return allowed;
    }

    public void assignTo(RescueTeam team) throws InvalidStatusChangeException {
        if (!canChangeTo(IncidentStatus.ASSIGNED)) {
            throw new InvalidStatusChangeException(
                    "Cannot assign: incident is " + status
                            + " (only PENDING_ASSIGNMENT may be assigned).");
        }
        if (team == null) {
            throw new InvalidStatusChangeException(
                    "Cannot assign: no team supplied.");
        }
        this.status = IncidentStatus.ASSIGNED;
        this.assignedTeam = team;
    }

    public void startRescue() throws InvalidStatusChangeException {
        if (!canChangeTo(IncidentStatus.IN_PROGRESS)) {
            throw new InvalidStatusChangeException(
                    "Cannot start: incident is " + status
                            + " (only ASSIGNED may be started).");
        }
        this.status = IncidentStatus.IN_PROGRESS;
    }

    public void release() throws InvalidStatusChangeException {
        if (!canChangeTo(IncidentStatus.PENDING_ASSIGNMENT)) {
            throw new InvalidStatusChangeException(
                    "Cannot release: incident is " + status
                            + " (only ASSIGNED or IN_PROGRESS may be released).");
        }
        this.status = IncidentStatus.PENDING_ASSIGNMENT;
        this.assignedTeam = null;
    }

    public void cancel() throws InvalidStatusChangeException {
        if (!canChangeTo(IncidentStatus.CANCELLED)) {
            throw new InvalidStatusChangeException(
                    "Cannot cancel: incident is " + status
                            + " (only PENDING_ASSIGNMENT, ASSIGNED or IN_PROGRESS may be cancelled).");
        }
        this.status = IncidentStatus.CANCELLED;
        this.assignedTeam = null;
    }

    public void complete(String outcome)
            throws InvalidStatusChangeException, InvalidIncidentException {
        if (!canChangeTo(IncidentStatus.COMPLETED)) {
            throw new InvalidStatusChangeException(
                    "Cannot complete: incident is " + status
                            + " (only IN_PROGRESS may be completed).");
        }
        if (outcome == null) {
            throw new InvalidIncidentException("Outcome must not be empty.");
        }
        String trimmed = outcome.trim();
        if (trimmed.isEmpty()) {
            throw new InvalidIncidentException("Outcome must not be empty.");
        }
        if (trimmed.contains(",")) {
            throw new InvalidIncidentException(
                    "Outcome must not contain a comma (it would break the CSV row).");
        }
        if (trimmed.contains(";")) {
            throw new InvalidIncidentException("Outcome must not contain a semicolon.");
        }
        this.status = IncidentStatus.COMPLETED;
        this.outcome = trimmed;
    }


    public Set<RescueSkill> getRequiredSkills() {
        Set<RescueSkill> required = new HashSet<>(location.getType().getRequiredSkills());
        if (condition == AnimalCondition.INJURED) {
            required.add(RescueSkill.ANIMAL_FIRST_AID);
        }
        return Collections.unmodifiableSet(required);
    }

    public boolean isActive() {
        return status == IncidentStatus.ASSIGNED || status == IncidentStatus.IN_PROGRESS;
    }


    public String getIncidentId() {
        return incidentId;
    }

    public LocalDateTime getReportedAt() {
        return reportedAt;
    }

    public Animal getAnimal() {
        return animal;
    }

    public AnimalCondition getCondition() {
        return condition;
    }

    public int getAnimalCount() {
        return animalCount;
    }

    public boolean isImmediateDanger() {
        return immediateDanger;
    }

    public Location getLocation() {
        return location;
    }

    public Set<Equipment> getRequiredEquipment() {
        return Collections.unmodifiableSet(new HashSet<>(requiredEquipment));
    }

    public ContactDetails getReporter() {
        return reporter;
    }

    public int getPriorityScore() {
        return priorityScore;
    }

    public PriorityLevel getPriorityLevel() {
        return priorityLevel;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public RescueTeam getAssignedTeam() {
        return assignedTeam;
    }

    public String getOutcome() {
        return outcome;
    }
}