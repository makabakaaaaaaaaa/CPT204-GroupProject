package model;

import java.util.List;

/**
 * Represents a shortest-path result for a route request.
 */
public class PathResult {
    private String start;
    private String end;
    private List<String> waypoints;
    private List<String> path;
    private double totalCost;

    public PathResult() {
        // TODO: Initialize path result fields.
    }

    public PathResult(String start, String end, List<String> waypoints, List<String> path, double totalCost) {
        // TODO: Initialize path result fields with input values.
    }

    public String getStart() {
        // TODO: Return start location id.
        return null;
    }

    public String getEnd() {
        // TODO: Return end location id.
        return null;
    }

    public List<String> getWaypoints() {
        // TODO: Return waypoint location ids.
        return List.of();
    }

    public List<String> getPath() {
        // TODO: Return full path location ids.
        return List.of();
    }

    public double getTotalCost() {
        // TODO: Return total path cost.
        return 0;
    }
}
