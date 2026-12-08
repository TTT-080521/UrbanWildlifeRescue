package rescue;

public class PriorityCalculator {

    private static final int DANGER_POINTS = 50;


    public PriorityLevel assess(RescueIncident incident) {
        int score = calculateScore(incident);
        incident.setPriority(score);
        return incident.getPriorityLevel();
    }

    private int conditionPoints(AnimalCondition condition) {
        switch (condition) {
            case INJURED:
                return 30;
            case TRAPPED:
                return 25;
            case ABANDONED:
                return 15;
            case DISPLACED:
                return 10;
            default:
                return 0;
        }
    }

    private int countPoints(int count) {
        if (count <= 1) {
            return 0;
        }
        if (count <= 5) {
            return 5;
        }
        if (count <= 20) {
            return 10;
        }
        return 15;
    }

    private int locationPoints(LocationType type) {
        switch (type) {
            case ROAD:
                return 20;
            case WATER:
                return 20;
            case HEIGHT:
                return 15;
            case CONFINED_SPACE:
                return 15;
            case BUILDING:
                return 5;
            case OPEN_GROUND:
                return 0;
            default:
                return 0;
        }
    }

    public int calculateScore(RescueIncident incident) {
        int score = 0;
        score += conditionPoints(incident.getCondition());
        if (incident.isImmediateDanger()) {
            score += DANGER_POINTS;
        }
        score += countPoints(incident.getAnimalCount());
        score += locationPoints(incident.getLocation().getType());
        score += incident.getAnimal().getRiskPoints();
        return score;
    }
}