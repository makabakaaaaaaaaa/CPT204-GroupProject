package visualization.taskb;

import graph.AStarSolver;
import graph.DijkstraSolver;
import graph.IdaStarSolver;
import graph.WeightedGraph;
import io.GraphDataLoader;
import io.SelectedTargetReader;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.CandidateLocation;
import model.Edge;
import model.PathResult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Adapter that computes and provides Task B route data for JavaFX views.
 */
public class TaskBResultAdapter {
    private static final int SUMMARY_AVG_RUNS = 20;

    private final List<RouteCase> routeCases;
    private final Map<String, Map<String, Long>> runtimeComparisonData;
    private final Map<String, Map<String, Long>> summaryAverageRuntimeData;

    public TaskBResultAdapter() {
        this.routeCases = buildCases();
        this.runtimeComparisonData = new LinkedHashMap<>();
        this.summaryAverageRuntimeData = buildAverageRuntimeData(SUMMARY_AVG_RUNS);
        rerunRuntimeMeasurements();
    }

    public List<String> getCaseNames() {
        List<String> names = new ArrayList<>();
        for (RouteCase routeCase : routeCases) {
            names.add(routeCase.caseName());
        }
        return names;
    }

    public RouteCase getCaseByName(String caseName) {
        for (RouteCase routeCase : routeCases) {
            if (routeCase.caseName().equals(caseName)) {
                return routeCase;
            }
        }
        return routeCases.get(0);
    }

    public ObservableList<CaseSummaryRow> getSummaryRows() {
        ObservableList<CaseSummaryRow> rows = FXCollections.observableArrayList();
        for (RouteCase routeCase : routeCases) {
            Map<String, Long> runtimeMap = summaryAverageRuntimeData.getOrDefault(routeCase.caseName(), Map.of());
            rows.add(new CaseSummaryRow(
                    routeCase.caseName().replace("Case ", ""),
                    routeCase.pathNodes().size(),
                    routeCase.totalCost(),
                    formatRuntimeMs(runtimeMap.getOrDefault("Dijkstra", 0L)),
                    formatRuntimeMs(runtimeMap.getOrDefault("A*", 0L)),
                    formatRuntimeMs(runtimeMap.getOrDefault("IDA*", 0L))
            ));
        }
        return rows;
    }

    public Map<String, Long> getRuntimeComparisonDataForCase(String caseName) {
        return runtimeComparisonData.getOrDefault(caseName, Map.of());
    }

    public void rerunRuntimeMeasurements() {
        runtimeComparisonData.clear();
        runtimeComparisonData.putAll(buildRuntimeComparisonData());
    }

    private Map<String, Map<String, Long>> buildAverageRuntimeData(int runs) {
        int safeRuns = Math.max(1, runs);
        Map<String, Map<String, Long>> sums = new LinkedHashMap<>();
        for (int i = 0; i < safeRuns; i++) {
            Map<String, Map<String, Long>> once = buildRuntimeComparisonData();
            for (Map.Entry<String, Map<String, Long>> caseEntry : once.entrySet()) {
                String caseName = caseEntry.getKey();
                Map<String, Long> caseSums = sums.computeIfAbsent(caseName, ignored -> new LinkedHashMap<>());
                for (Map.Entry<String, Long> algEntry : caseEntry.getValue().entrySet()) {
                    caseSums.merge(algEntry.getKey(), algEntry.getValue(), Long::sum);
                }
            }
        }

        Map<String, Map<String, Long>> averages = new LinkedHashMap<>();
        for (Map.Entry<String, Map<String, Long>> caseEntry : sums.entrySet()) {
            Map<String, Long> caseAvg = new LinkedHashMap<>();
            for (Map.Entry<String, Long> algEntry : caseEntry.getValue().entrySet()) {
                caseAvg.put(algEntry.getKey(), algEntry.getValue() / safeRuns);
            }
            averages.put(caseEntry.getKey(), caseAvg);
        }
        return averages;
    }

    private List<RouteCase> buildCases() {
        SelectedTargetReader targetReader = new SelectedTargetReader();
        List<CandidateLocation> targets = targetReader.readSelectedTargets("output/selected_targets.csv");

        GraphDataLoader loader = new GraphDataLoader();
        List<Edge> edges = loader.readPaths("src/data/paths.csv");
        Map<String, Integer> nodeToIndex = loader.getNodeToIndex();
        List<String> indexToNodeList = loader.getIndexToNode();

        Map<Integer, String> indexToNode = new HashMap<>();
        for (int i = 0; i < indexToNodeList.size(); i++) {
            indexToNode.put(i, indexToNodeList.get(i));
        }

        WeightedGraph graph = new WeightedGraph(indexToNodeList.size());
        for (Edge edge : edges) {
            graph.addUndirectedEdge(edge.getFrom(), edge.getTo(), edge.getWeight());
        }
        DijkstraSolver solver = new DijkstraSolver(graph);

        List<CaseSpec> caseSpecs = buildCaseSpecs(targets);
        List<RouteCase> cases = new ArrayList<>();
        for (CaseSpec spec : caseSpecs) {
            cases.add(buildCase(spec.caseName(), spec.caseLabel(), nodeToIndex, indexToNode, solver,
                    spec.startId(), spec.waypointIds(), spec.endId()));
        }
        return cases;
    }

    private Map<String, Map<String, Long>> buildRuntimeComparisonData() {
        SelectedTargetReader targetReader = new SelectedTargetReader();
        List<CandidateLocation> targets = targetReader.readSelectedTargets("output/selected_targets.csv");

        GraphDataLoader loader = new GraphDataLoader();
        List<Edge> edges = loader.readPaths("src/data/paths.csv");
        Map<String, Integer> nodeToIndex = loader.getNodeToIndex();
        List<String> indexToNodeList = loader.getIndexToNode();

        WeightedGraph graph = new WeightedGraph(indexToNodeList.size());
        for (Edge edge : edges) {
            graph.addUndirectedEdge(edge.getFrom(), edge.getTo(), edge.getWeight());
        }

        DijkstraSolver dijkstraSolver = new DijkstraSolver(graph);
        AStarSolver aStarSolver = new AStarSolver(graph);
        IdaStarSolver idaStarSolver = new IdaStarSolver(graph);

        List<CaseSpec> caseSpecs = buildCaseSpecs(targets);
        Map<String, Map<String, Long>> result = new LinkedHashMap<>();
        for (CaseSpec spec : caseSpecs) {
            int start = nodeToIndex.get(spec.startId());
            int end = nodeToIndex.get(spec.endId());
            List<Integer> waypointIndices = new ArrayList<>();
            for (String waypointId : spec.waypointIds()) {
                waypointIndices.add(nodeToIndex.get(waypointId));
            }

            Map<String, Long> perAlgorithm = new LinkedHashMap<>();
            perAlgorithm.put("Dijkstra", measureRuntime(() -> {
                if (waypointIndices.isEmpty()) {
                    dijkstraSolver.findShortestPath(start, end);
                } else {
                    dijkstraSolver.findShortestPathThroughWaypoints(start, waypointIndices, end);
                }
            }));
            perAlgorithm.put("A*", measureRuntime(() -> {
                if (waypointIndices.isEmpty()) {
                    aStarSolver.findShortestPath(start, end);
                } else {
                    aStarSolver.findShortestPathThroughWaypoints(start, waypointIndices, end);
                }
            }));
            perAlgorithm.put("IDA*", measureRuntime(() -> {
                if (waypointIndices.isEmpty()) {
                    idaStarSolver.findShortestPath(start, end);
                } else {
                    idaStarSolver.findShortestPathThroughWaypoints(start, waypointIndices, end);
                }
            }));

            result.put(spec.caseName(), perAlgorithm);
        }
        return result;
    }

    private List<CaseSpec> buildCaseSpecs(List<CandidateLocation> targets) {
        return List.of(
                new CaseSpec("Case 1", "A1 -> A1", targets.get(0).getLocationId(), List.of(), targets.get(0).getLocationId()),
                new CaseSpec("Case 2", "A1 -> A10", targets.get(0).getLocationId(), List.of(), targets.get(9).getLocationId()),
                new CaseSpec("Case 3", "A1 -> B1 via B5", targets.get(0).getLocationId(),
                        List.of(targets.get(14).getLocationId()), targets.get(10).getLocationId()),
                new CaseSpec("Case 4", "A1 -> C1 via B5 & C5", targets.get(0).getLocationId(),
                        List.of(targets.get(14).getLocationId(), targets.get(24).getLocationId()), targets.get(20).getLocationId())
        );
    }

    private long measureRuntime(Runnable runnable) {
        long startTime = System.nanoTime();
        runnable.run();
        long endTime = System.nanoTime();
        return endTime - startTime;
    }

    private String formatRuntimeMs(long runtimeNs) {
        double runtimeMs = runtimeNs / 1_000_000.0;
        return String.format(Locale.US, "%.3f ms", runtimeMs);
    }

    private RouteCase buildCase(String caseName,
                                String caseLabel,
                                Map<String, Integer> nodeToIndex,
                                Map<Integer, String> indexToNode,
                                DijkstraSolver solver,
                                String startId,
                                List<String> waypointIds,
                                String endId) {
        int start = nodeToIndex.get(startId);
        int end = nodeToIndex.get(endId);
        List<Integer> waypointIndices = new ArrayList<>();
        for (String waypointId : waypointIds) {
            waypointIndices.add(nodeToIndex.get(waypointId));
        }

        PathResult result = waypointIndices.isEmpty()
                ? solver.findShortestPath(start, end)
                : solver.findShortestPathThroughWaypoints(start, waypointIndices, end);

        List<String> pathNodes = new ArrayList<>();
        for (Integer idx : result.getPath()) {
            pathNodes.add(indexToNode.get(idx));
        }

        ObservableList<RouteStepRow> rows = FXCollections.observableArrayList();
        for (int i = 0; i < pathNodes.size(); i++) {
            String nodeId = pathNodes.get(i);
            String type = "Node";
            if (i == 0) {
                type = "Start";
            } else if (i == pathNodes.size() - 1) {
                type = "End";
            } else if (waypointIds.contains(nodeId)) {
                type = "Waypoint";
            }
            rows.add(new RouteStepRow(i + 1, nodeId, type));
        }

        return new RouteCase(
                caseName,
                caseLabel,
                startId,
                endId,
                waypointIds,
                pathNodes,
                rows,
                result.getTotalCost()
        );
    }

    public record RouteCase(
            String caseName,
            String caseLabel,
            String startId,
            String endId,
            List<String> waypoints,
            List<String> pathNodes,
            ObservableList<RouteStepRow> steps,
            double totalCost
    ) {
        public String totalCostText() {
            return String.format(Locale.US, "%.1f", totalCost);
        }
    }

    public static class RouteStepRow {
        private final int step;
        private final String locationId;
        private final String type;

        public RouteStepRow(int step, String locationId, String type) {
            this.step = step;
            this.locationId = locationId;
            this.type = type;
        }

        public int getStep() {
            return step;
        }

        public String getLocationId() {
            return locationId;
        }

        public String getType() {
            return type;
        }
    }

    public static class CaseSummaryRow {
        private final String caseNumber;
        private final int nodes;
        private final double totalCost;
        private final String dijkstraRuntime;
        private final String aStarRuntime;
        private final String idaStarRuntime;

        public CaseSummaryRow(String caseNumber,
                              int nodes,
                              double totalCost,
                              String dijkstraRuntime,
                              String aStarRuntime,
                              String idaStarRuntime) {
            this.caseNumber = caseNumber;
            this.nodes = nodes;
            this.totalCost = totalCost;
            this.dijkstraRuntime = dijkstraRuntime;
            this.aStarRuntime = aStarRuntime;
            this.idaStarRuntime = idaStarRuntime;
        }

        public String getCaseNumber() {
            return caseNumber;
        }

        public int getNodes() {
            return nodes;
        }

        public double getTotalCost() {
            return totalCost;
        }

        public String getDijkstraRuntime() {
            return dijkstraRuntime;
        }

        public String getAStarRuntime() {
            return aStarRuntime;
        }

        public String getIdaStarRuntime() {
            return idaStarRuntime;
        }
    }

    private record CaseSpec(
            String caseName,
            String caseLabel,
            String startId,
            List<String> waypointIds,
            String endId
    ) {
    }
}
