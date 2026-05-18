package graph;

/**
 * Stores a location id and distance value for shortest-path processing.
 */
public class NodeDistance {
    private int locationId;
    private double distance;

    public NodeDistance() {

    }

    public NodeDistance(int locationId, double distance) {
        this.locationId = locationId;
        this.distance = distance;
    }

    public int getLocationId() {
        return this.locationId;
    }

    public double getDistance() {
        return this.distance;
    }
}
