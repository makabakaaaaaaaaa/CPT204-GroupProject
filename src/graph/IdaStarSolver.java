package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import model.Edge;
import model.PathResult;

/**
 * IDA* shortest-path solver for weighted graphs.
 */
public class IdaStarSolver {
    private final WeightedGraph graph;

    @FunctionalInterface
    public interface Heuristic {
        double estimate(int node, int goal);
    }

    public IdaStarSolver(WeightedGraph graph) {
        this.graph = graph;
    }

    public PathResult findShortestPath(int start, int end) {
        return findShortestPath(start, end, (node, goal) -> 0.0);
    }

    public PathResult findShortestPath(int start, int end, Heuristic heuristic) {
        if (!graph.containsLocation(start) || !graph.containsLocation(end)) {
            return new PathResult(start, end, Collections.emptyList(), Collections.emptyList(), Double.POSITIVE_INFINITY);
        }
        if (heuristic == null) {
            heuristic = (node, goal) -> 0.0;
        }

        int n = graph.getSize();
        boolean[] onPath = new boolean[n];
        List<Integer> path = new ArrayList<>();
        path.add(start);
        onPath[start] = true;

        SearchState state = new SearchState(end, heuristic, onPath, path);

        double bound = heuristic.estimate(start, end);
        while (!Double.isInfinite(bound)) {
            double t = search(start, 0.0, bound, state);
            if (state.found) {
                return new PathResult(start, end, Collections.emptyList(), new ArrayList<>(state.path), state.solutionCost);
            }
            if (Double.isInfinite(t)) {
                break;
            }
            bound = t;
        }

        return new PathResult(start, end, Collections.emptyList(), Collections.emptyList(), Double.POSITIVE_INFINITY);
    }

    public PathResult findShortestPathThroughWaypoints(int start, List<Integer> waypoints, int end) {
        return findShortestPathThroughWaypoints(start, waypoints, end, (node, goal) -> 0.0);
    }

    public PathResult findShortestPathThroughWaypoints(int start, List<Integer> waypoints, int end, Heuristic heuristic) {
        if (waypoints == null) {
            waypoints = Collections.emptyList();
        }
        List<Integer> fullPath = new ArrayList<>();
        double totalCost = 0.0;
        int currentStart = start;

        for (int waypoint : waypoints) {
            PathResult segment = findShortestPath(currentStart, waypoint, heuristic);
            if (Double.isInfinite(segment.getTotalCost())) {
                return new PathResult(start, end, waypoints, Collections.emptyList(), Double.POSITIVE_INFINITY);
            }

            List<Integer> segmentPath = new ArrayList<>(segment.getPath());
            if (!fullPath.isEmpty()) {
                segmentPath.remove(0);
            }
            fullPath.addAll(segmentPath);

            totalCost += segment.getTotalCost();
            currentStart = waypoint;
        }

        PathResult finalSegment = findShortestPath(currentStart, end, heuristic);
        if (Double.isInfinite(finalSegment.getTotalCost())) {
            return new PathResult(start, end, waypoints, Collections.emptyList(), Double.POSITIVE_INFINITY);
        }

        List<Integer> finalPath = new ArrayList<>(finalSegment.getPath());
        if (!fullPath.isEmpty()) {
            finalPath.remove(0);
        }
        fullPath.addAll(finalPath);
        totalCost += finalSegment.getTotalCost();

        return new PathResult(start, end, waypoints, fullPath, totalCost);
    }

    private double search(int node, double g, double bound, SearchState state) {
        double f = g + state.heuristic.estimate(node, state.goal);
        if (f > bound) {
            return f;
        }

        if (node == state.goal) {
            state.solutionCost = g;
            state.found = true;
            return g;
        }

        double minExceeded = Double.POSITIVE_INFINITY;

        for (Edge edge : graph.getNeighbors(node)) {
            int next = edge.getTo();
            double w = edge.getWeight();

            if (w < 0) {
                throw new IllegalArgumentException("IDA* does not support negative edge weights.");
            }
            if (state.onPath[next]) {
                continue;
            }

            state.onPath[next] = true;
            state.path.add(next);

            double t = search(next, g + w, bound, state);
            if (state.found) {
                return t;
            }
            if (t < minExceeded) {
                minExceeded = t;
            }

            state.path.remove(state.path.size() - 1);
            state.onPath[next] = false;
        }

        return minExceeded;
    }

    private static class SearchState {
        private final int goal;
        private final Heuristic heuristic;
        private final boolean[] onPath;
        private final List<Integer> path;
        private boolean found;
        private double solutionCost;

        private SearchState(int goal, Heuristic heuristic, boolean[] onPath, List<Integer> path) {
            this.goal = goal;
            this.heuristic = heuristic;
            this.onPath = onPath;
            this.path = path;
            this.found = false;
            this.solutionCost = Double.POSITIVE_INFINITY;
        }
    }
}
