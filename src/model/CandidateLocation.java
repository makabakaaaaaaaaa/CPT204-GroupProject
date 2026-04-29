package model;

/**
 * Represents one candidate location and its priority score.
 */
public class CandidateLocation {
    private String locationId;
    private double priorityScore;

    public CandidateLocation() {
        this.locationId = "";
        this.priorityScore = 0.0;
    }

    public CandidateLocation(String locationId, double priorityScore) {
        this.locationId = locationId;
        this.priorityScore = priorityScore;
    }

    public String getLocationId() {
        return this.locationId;
    }

    public double getPriorityScore() {
        return this.priorityScore;
    }

    @Override
    public String toString() {
        return "CandidateLocation [locationId=" + locationId
                + ", priorityScore=" + priorityScore
                + "]";
    }
}
