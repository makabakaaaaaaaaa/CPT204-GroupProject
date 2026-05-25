package app;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import graph.AStarSolver;
import graph.DijkstraSolver;
import graph.IdaStarSolver;
import graph.WeightedGraph;
import io.GraphDataLoader;
import io.SelectedTargetReader;
import model.CandidateLocation;
import model.Edge;
import model.PathResult;

/**
 * Coordinates the Task B workflow skeleton.
 */
public class TaskBRunner {

    private List<CandidateLocation> selectedTargets;
    private WeightedGraph graph;
    private Map<String, Integer> nodeToIndex;
    private Map<Integer, String> indexToNode;

    public static void run() {
        TaskBRunner runner = new TaskBRunner();
        runner.loadSelectedTargets();
        runner.loadGraphData();

        DijkstraSolver dijkstraSolver = new DijkstraSolver(runner.graph);
        AStarSolver aStarSolver = new AStarSolver(runner.graph);
        IdaStarSolver idaStarSolver = new IdaStarSolver(runner.graph);

        runner.runAllCasesForAlgorithm("Dijkstra", new PathSolver() {
            @Override
            public PathResult findShortestPath(int start, int end) {
                return dijkstraSolver.findShortestPath(start, end);
            }

            @Override
            public PathResult findShortestPathThroughWaypoints(int start, List<Integer> waypoints, int end) {
                return dijkstraSolver.findShortestPathThroughWaypoints(start, waypoints, end);
            }
        });

        runner.runAllCasesForAlgorithm("A*", new PathSolver() {
            @Override
            public PathResult findShortestPath(int start, int end) {
                return aStarSolver.findShortestPath(start, end);
            }

            @Override
            public PathResult findShortestPathThroughWaypoints(int start, List<Integer> waypoints, int end) {
                return aStarSolver.findShortestPathThroughWaypoints(start, waypoints, end);
            }
        });

        runner.runAllCasesForAlgorithm("IDA*", new PathSolver() {
            @Override
            public PathResult findShortestPath(int start, int end) {
                return idaStarSolver.findShortestPath(start, end);
            }

            @Override
            public PathResult findShortestPathThroughWaypoints(int start, List<Integer> waypoints, int end) {
                return idaStarSolver.findShortestPathThroughWaypoints(start, waypoints, end);
            }
        });
    }

    public void loadSelectedTargets() {
        SelectedTargetReader reader = new SelectedTargetReader();
        selectedTargets = reader.readSelectedTargets("output/selected_targets.csv");
    }

    public void loadGraphData() {
        GraphDataLoader loader = new GraphDataLoader();
        List<Edge> edges = loader.readPaths("src/data/paths.csv");

        nodeToIndex = loader.getNodeToIndex();
        indexToNode = new HashMap<>();
        List<String> indexList = loader.getIndexToNode();
        for (int i = 0; i < indexList.size(); i++) {
            indexToNode.put(i, indexList.get(i));
        }

        graph = new WeightedGraph(indexList.size());
        for (Edge e : edges) {
            graph.addUndirectedEdge(e.getFrom(), e.getTo(), e.getWeight());
        }
    }

    private void runAllCasesForAlgorithm(String algorithmName, PathSolver solver) {
        System.out.println("=== " + algorithmName + " ===");

        long totalRuntime = 0L;
        totalRuntime += runCaseOne(algorithmName, solver);
        totalRuntime += runCaseTwo(algorithmName, solver);
        totalRuntime += runCaseThree(algorithmName, solver);
        totalRuntime += runCaseFour(algorithmName, solver);

        System.out.println("[" + algorithmName + "] Total Runtime: " + totalRuntime + " ns");
    }

    private long runCaseOne(String algorithmName, PathSolver solver) {
        CandidateLocation start = selectedTargets.get(0);

        int startID = nodeToIndex.get(start.getLocationId());
        TimedPathResult result = measureShortestPath(solver, startID, startID);

        return printCaseResult(algorithmName, 1, result);
    }

    private long runCaseTwo(String algorithmName, PathSolver solver) {
        CandidateLocation start = selectedTargets.get(0);
        CandidateLocation end = selectedTargets.get(9);

        int startID = nodeToIndex.get(start.getLocationId());
        int endID = nodeToIndex.get(end.getLocationId());
        TimedPathResult result = measureShortestPath(solver, startID, endID);

        return printCaseResult(algorithmName, 2, result);
    }

    private long runCaseThree(String algorithmName, PathSolver solver) {
        CandidateLocation start = selectedTargets.get(0);
        CandidateLocation waypoint = selectedTargets.get(14);
        CandidateLocation end = selectedTargets.get(10);

        int startID = nodeToIndex.get(start.getLocationId());
        int waypointID = nodeToIndex.get(waypoint.getLocationId());
        int endID = nodeToIndex.get(end.getLocationId());

        TimedPathResult result = measureShortestPathThroughWaypoints(solver, startID, Arrays.asList(waypointID), endID);
        return printCaseResult(algorithmName, 3, result);
    }

    private long runCaseFour(String algorithmName, PathSolver solver) {
        CandidateLocation start = selectedTargets.get(0);
        CandidateLocation waypoint1 = selectedTargets.get(14);
        CandidateLocation waypoint2 = selectedTargets.get(24);
        CandidateLocation end = selectedTargets.get(20);

        int startID = nodeToIndex.get(start.getLocationId());
        int waypoint1ID = nodeToIndex.get(waypoint1.getLocationId());
        int waypoint2ID = nodeToIndex.get(waypoint2.getLocationId());
        int endID = nodeToIndex.get(end.getLocationId());

        TimedPathResult result = measureShortestPathThroughWaypoints(solver, startID, Arrays.asList(waypoint1ID, waypoint2ID), endID);
        return printCaseResult(algorithmName, 4, result);
    }

    private TimedPathResult measureShortestPath(PathSolver solver, int start, int end) {
        long startTime = System.nanoTime();
        PathResult pathResult = solver.findShortestPath(start, end);
        long endTime = System.nanoTime();
        return new TimedPathResult(pathResult, endTime - startTime);
    }

    private TimedPathResult measureShortestPathThroughWaypoints(PathSolver solver, int start, List<Integer> waypoints, int end) {
        long startTime = System.nanoTime();
        PathResult pathResult = solver.findShortestPathThroughWaypoints(start, waypoints, end);
        long endTime = System.nanoTime();
        return new TimedPathResult(pathResult, endTime - startTime);
    }

    private long printCaseResult(String algorithmName, int caseNumber, TimedPathResult timedResult) {
        List<String> pathStr = mapPathIndicesToNames(timedResult.pathResult.getPath());

        System.out.println("[" + algorithmName + "] Case " + caseNumber + " Path: " + pathStr);
        System.out.println("Total Cost: " + timedResult.pathResult.getTotalCost());
        System.out.println("Runtime: " + timedResult.runtime + " ns");

        return timedResult.runtime;
    }

    public List<String> getRequiredCases() {
        return Arrays.asList(
                "Case 1: A1 -> A1",
                "Case 2: A1 -> A10",
                "Case 3: A1 -> B1 via B5",
                "Case 4: A1 -> C1 via B5 & C5"
        );
    }

    private List<String> mapPathIndicesToNames(List<Integer> pathIndices) {
        List<String> pathNames = new ArrayList<>();
        for (int idx : pathIndices) {
            pathNames.add(indexToNode.get(idx));
        }
        return pathNames;
    }

    private interface PathSolver {
        PathResult findShortestPath(int start, int end);

        PathResult findShortestPathThroughWaypoints(int start, List<Integer> waypoints, int end);
    }

    private static class TimedPathResult {
        private final PathResult pathResult;
        private final long runtime;

        private TimedPathResult(PathResult base, long runtime) {
            this.pathResult = base;
            this.runtime = runtime;
        }
    }
}
