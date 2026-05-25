package graph;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

import model.Edge;
import model.PathResult;

/**
 * A* shortest-path solver for weighted graphs.
 */
public class AStarSolver {
    private final WeightedGraph graph;

    @FunctionalInterface
    public interface Heuristic {
        double estimate(int node, int goal);
    }

    public AStarSolver(WeightedGraph graph) {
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
        double[] gScore = new double[n];
        int[] parent = new int[n];
        boolean[] closed = new boolean[n];

        Arrays.fill(gScore, Double.POSITIVE_INFINITY);
        Arrays.fill(parent, -1);

        PriorityQueue<NodeDistance> open = new PriorityQueue<>((a, b) -> Double.compare(a.getDistance(), b.getDistance()));

        gScore[start] = 0.0;
        open.offer(new NodeDistance(start, heuristic.estimate(start, end)));

        while (!open.isEmpty()) {
            NodeDistance current = open.poll();
            int u = current.getLocationId();

            if (closed[u]) {
                continue;
            }
            // This closed-set behavior is optimal when the heuristic is consistent.
            closed[u] = true;

            if (u == end) {
                List<Integer> path = reconstructPath(parent, end);
                return new PathResult(start, end, Collections.emptyList(), path, gScore[end]);
            }

            for (Edge edge : graph.getNeighbors(u)) {
                int v = edge.getTo();
                double w = edge.getWeight();

                if (w < 0) {
                    throw new IllegalArgumentException("A* does not support negative edge weights.");
                }
                if (closed[v]) {
                    continue;
                }

                double tentativeG = gScore[u] + w;
                if (tentativeG < gScore[v]) {
                    gScore[v] = tentativeG;
                    parent[v] = u;
                    double fScore = tentativeG + heuristic.estimate(v, end);
                    open.offer(new NodeDistance(v, fScore));
                }
            }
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

    private List<Integer> reconstructPath(int[] parent, int end) {
        List<Integer> path = new ArrayList<>();
        int cur = end;
        while (cur != -1) {
            path.add(0, cur);
            cur = parent[cur];
        }
        return path;
    }
}
