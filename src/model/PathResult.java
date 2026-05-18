package model;

import java.util.List;

/**
 * Represents a shortest-path result for a route request.
 */
public class PathResult {
    private int start;
    private int end;
    private List<Integer> waypoints;
    private List<Integer> path;
    private double totalCost;

    public PathResult() {
    }

    public PathResult(int start, int end, List<Integer> waypoints, List<Integer> path, double totalCost) {
        this.start = start;
        this.end = end;
        this.waypoints = waypoints;
        this.path = path;
        this.totalCost = totalCost;
    }

    public int getStart() {
        return this.start;
    }

    public int getEnd() {
        return this.end;
    }

    public List<Integer> getWaypoints() {
        return this.waypoints;
    }

    public List<Integer> getPath() {
        return this.path;
    }

    public double getTotalCost() {
        return this.totalCost;
    }
}
