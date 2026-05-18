package app;

import java.util.*;
import graph.DijkstraSolver;
import graph.WeightedGraph;
import io.SelectedTargetReader;
import io.GraphDataLoader;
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
    private DijkstraSolver solver;

    public static void run() {
        TaskBRunner runner = new TaskBRunner();
        runner.loadSelectedTargets();
        runner.loadGraphData();

        System.out.println("=== Case 1 ===");
        runner.runCaseOne();

        System.out.println("=== Case 2 ===");
        runner.runCaseTwo();

        System.out.println("=== Case 3 ===");
        runner.runCaseThree();

        System.out.println("=== Case 4 ===");
        runner.runCaseFour();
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

        solver = new DijkstraSolver(graph);
    }

    public void runCaseOne() {
        CandidateLocation start = selectedTargets.get(0);
        int startID = nodeToIndex.get(start.getLocationId());

        PathResult result = solver.findShortestPath(startID, startID);

        List<String> pathStr = mapPathIndicesToNames(result.getPath());

        System.out.println("Case 1 Path: " + pathStr);
        System.out.println("Total Cost: " + result.getTotalCost());
    }

    public void runCaseTwo() {
        CandidateLocation start = selectedTargets.get(0);
        CandidateLocation end = selectedTargets.get(9);

        int startID = nodeToIndex.get(start.getLocationId());
        int endID = nodeToIndex.get(end.getLocationId());

        PathResult result = solver.findShortestPath(startID, endID);

        List<String> pathStr = mapPathIndicesToNames(result.getPath());

        System.out.println("Case 2 Path: " + pathStr);
        System.out.println("Total Cost: " + result.getTotalCost());
    }

    public void runCaseThree() {
        CandidateLocation start = selectedTargets.get(0);
        CandidateLocation waypoint = selectedTargets.get(14);
        CandidateLocation end = selectedTargets.get(10);

        int startID = nodeToIndex.get(start.getLocationId());
        int waypointID = nodeToIndex.get(waypoint.getLocationId());
        int endID = nodeToIndex.get(end.getLocationId());

        PathResult result = solver.findShortestPathThroughWaypoints(startID, Arrays.asList(waypointID), endID);

        List<String> pathStr = mapPathIndicesToNames(result.getPath());

        System.out.println("Case 3 Path: " + pathStr);
        System.out.println("Total Cost: " + result.getTotalCost());
    }

    public void runCaseFour() {
        CandidateLocation start = selectedTargets.get(0);
        CandidateLocation waypoint1 = selectedTargets.get(14);
        CandidateLocation waypoint2 = selectedTargets.get(24);
        CandidateLocation end = selectedTargets.get(20);

        int startID = nodeToIndex.get(start.getLocationId());
        int waypoint1ID = nodeToIndex.get(waypoint1.getLocationId());
        int waypoint2ID = nodeToIndex.get(waypoint2.getLocationId());
        int endID = nodeToIndex.get(end.getLocationId());

        PathResult result = solver.findShortestPathThroughWaypoints(startID, Arrays.asList(waypoint1ID, waypoint2ID), endID);

        List<String> pathStr = mapPathIndicesToNames(result.getPath());

        System.out.println("Case 4 Path: " + pathStr);
        System.out.println("Total Cost: " + result.getTotalCost());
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
}
