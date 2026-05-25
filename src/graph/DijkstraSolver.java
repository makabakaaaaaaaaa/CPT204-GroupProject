package graph;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import model.PathResult;
import model.Edge;

/**
 * Defines shortest-path solving method signatures for weighted graphs.
 */
public class DijkstraSolver {
    private WeightedGraph graph;
    public DijkstraSolver(WeightedGraph graph) {
        this.graph = graph;
    }

    public PathResult findShortestPath(int start, int end) {
        if (!graph.containsLocation(start) || !graph.containsLocation(end)) {
            return new PathResult(start, end, Collections.emptyList(), Collections.emptyList(), Double.POSITIVE_INFINITY);
        }

        int n = graph.getSize();
        double[] cost = new double[n];
        int[] parent = new int[n];
        boolean[] visited = new boolean[n];

        for (int i = 0; i < cost.length; i++)
            cost[i] = Double.POSITIVE_INFINITY;
        cost[start] = 0;

        Arrays.fill(parent, -1);

        for (int i = 0; i < n; i++) {
            int u = -1;
            double currentMinCost = Double.POSITIVE_INFINITY;
            for (int j = 0; j < n; j++) {
                if (!visited[j]&& cost[j] < currentMinCost) {
                    currentMinCost = cost[j];
                    u = j;
                }

            }

            if(u == -1){
                break;
            }
            visited[u] = true;

            for(Edge e: graph.getNeighbors(u)){
                int v = e.getTo();
                double w = e.getWeight();
                if (w < 0) {
                    throw new IllegalArgumentException("Dijkstra does not support negative edge weights.");
                }
                if(!visited[v] && cost[v] > cost[u] + w){
                    cost[v] = cost[u] + w;
                    parent[v] = u;
                }

            }
        }

        if (Double.isInfinite(cost[end])) {
            return new PathResult(start, end, Collections.emptyList(), Collections.emptyList(), Double.POSITIVE_INFINITY);
        }

        List<Integer> path = new ArrayList<>();
        int curr = end;
        while(curr != -1){
            path.add(0,curr);
            curr = parent[curr];
        }

        double totalCost = cost[end];
        return new PathResult(start, end, Collections.emptyList(), path, totalCost);
    }

    public PathResult findShortestPathThroughWaypoints(int start, List<Integer> waypoints, int end) {
        if (waypoints == null) {
            waypoints = Collections.emptyList();
        }
        List<Integer> fullPath = new ArrayList<>();
        double totalCost = 0;

        int currStart = start;

        for(int point : waypoints){
            PathResult segment = findShortestPath(currStart, point);
            if (Double.isInfinite(segment.getTotalCost())) {
                return new PathResult(start, end, waypoints, Collections.emptyList(), Double.POSITIVE_INFINITY);
            }
            List<Integer> segmentPath = new ArrayList<>(segment.getPath());

            if(!fullPath.isEmpty()){
                segmentPath.remove(0);
            }

            fullPath.addAll(segmentPath);
            totalCost += segment.getTotalCost();
            currStart = point;
        }

        PathResult lastSegment = findShortestPath(currStart, end);
        if (Double.isInfinite(lastSegment.getTotalCost())) {
            return new PathResult(start, end, waypoints, Collections.emptyList(), Double.POSITIVE_INFINITY);
        }
        List<Integer> lastPath = new ArrayList<>(lastSegment.getPath());

        if(!fullPath.isEmpty()){
            lastPath.remove(0);
        }
        fullPath.addAll(lastPath);
        totalCost += lastSegment.getTotalCost();

        return new PathResult(start, end, waypoints, fullPath, totalCost);
    }
}
