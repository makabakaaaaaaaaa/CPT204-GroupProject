package visualization.taskb;

import graph.DijkstraSolver;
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
    private final List<RouteCase> routeCases;

    public TaskBResultAdapter() {
        this.routeCases = buildCases();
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
            rows.add(new CaseSummaryRow(
                    routeCase.caseLabel(),
                    routeCase.pathNodes().size(),
                    routeCase.totalCost(),
                    routeCase.waypoints().isEmpty() ? "-" : String.join(", ", routeCase.waypoints())
            ));
        }
        return rows;
    }

    public Map<String, Double> getComparisonData() {
        Map<String, Double> map = new LinkedHashMap<>();
        for (RouteCase routeCase : routeCases) {
            map.put(routeCase.caseName(), routeCase.totalCost());
        }
        return map;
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

        return List.of(
                buildCase("Case 1", "A1 -> A1", nodeToIndex, indexToNode, solver,
                        targets.get(0).getLocationId(), List.of(), targets.get(0).getLocationId()),
                buildCase("Case 2", "A1 -> A10", nodeToIndex, indexToNode, solver,
                        targets.get(0).getLocationId(), List.of(), targets.get(9).getLocationId()),
                buildCase("Case 3", "A1 -> B1 via B5", nodeToIndex, indexToNode, solver,
                        targets.get(0).getLocationId(), List.of(targets.get(14).getLocationId()), targets.get(10).getLocationId()),
                buildCase("Case 4", "A1 -> C1 via B5 & C5", nodeToIndex, indexToNode, solver,
                        targets.get(0).getLocationId(), List.of(targets.get(14).getLocationId(), targets.get(24).getLocationId()), targets.get(20).getLocationId())
        );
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
        private final String caseLabel;
        private final int nodes;
        private final double totalCost;
        private final String waypoint;

        public CaseSummaryRow(String caseLabel, int nodes, double totalCost, String waypoint) {
            this.caseLabel = caseLabel;
            this.nodes = nodes;
            this.totalCost = totalCost;
            this.waypoint = waypoint;
        }

        public String getCaseLabel() {
            return caseLabel;
        }

        public int getNodes() {
            return nodes;
        }

        public double getTotalCost() {
            return totalCost;
        }

        public String getWaypoint() {
            return waypoint;
        }
    }
}
