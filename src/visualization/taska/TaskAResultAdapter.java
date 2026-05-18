package visualization.taska;

import java.util.List;
import java.util.Map;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Adapter that provides in-memory Task A data for JavaFX views.
 */
public class TaskAResultAdapter {
    private final Map<String, Map<String, Long>> runtimeData;
    private final Map<String, String> insights;
    private final Map<String, String> fastestAlgorithms;
    private final Map<String, String> selectedTargetRanges;
    private final Map<String, String> consistency;
    private final Map<String, String> consistencyNotes;
    private final Map<String, String> dataProperty;
    private final Map<String, String> dataPropertyNote;
    private final Map<String, ObservableList<TargetRow>> topTargets;

    public TaskAResultAdapter() {
        runtimeData = Map.of(
                "Dataset A", Map.of("Bubble Sort", 185833L, "Quick Sort", 459233L, "Merge Sort", 1027233L),
                "Dataset B", Map.of("Bubble Sort", 8594366L, "Quick Sort", 221900L, "Merge Sort", 564033L),
                "Dataset C", Map.of("Bubble Sort", 1693766L, "Quick Sort", 253900L, "Merge Sort", 1264100L)
        );

        topTargets = Map.of(
                "Dataset A", buildTargets("Dataset A", false),
                "Dataset B", buildTargets("Dataset B", false),
                "Dataset C", buildTargets("Dataset C", true)
        );

        fastestAlgorithms = Map.of(
                "Dataset A", "Bubble Sort",
                "Dataset B", "Quick Sort",
                "Dataset C", "Quick Sort"
        );

        selectedTargetRanges = Map.of(
                "Dataset A", "L0001 - L0010",
                "Dataset B", "L0101 - L0110",
                "Dataset C", "L0201 - L0210"
        );

        consistency = Map.of(
                "Dataset A", "Passed",
                "Dataset B", "Passed",
                "Dataset C", "Passed"
        );

        consistencyNotes = Map.of(
                "Dataset A", "All algorithms match",
                "Dataset B", "All algorithms match",
                "Dataset C", "All algorithms match"
        );

        dataProperty = Map.of(
                "Dataset A", "Nearly Sorted",
                "Dataset B", "Unordered",
                "Dataset C", "Equal Scores"
        );

        dataPropertyNote = Map.of(
                "Dataset A", "Few inversions in the list",
                "Dataset B", "Random initial order",
                "Dataset C", "Many identical priority scores"
        );

        insights = Map.of(
                "Dataset A", "Dataset A is nearly sorted by priority score, so Bubble Sort benefits from early termination and fewer swaps.",
                "Dataset B", "Dataset B is unordered, so the optimized Quick Sort performs efficiently through partitioning.",
                "Dataset C", "Dataset C contains many equal scores. The tie-breaking rule by location ID ensures a consistent Top 10 result."
        );
    }

    private ObservableList<TargetRow> buildTargets(String datasetName, boolean fixedScore) {
        ObservableList<TargetRow> rows = FXCollections.observableArrayList();
        for (int i = 1; i <= 10; i++) {
            String locationId = buildLocationId(datasetName, i);
            double score = fixedScore ? 5000.0 : (10001.0 - i);
            rows.add(new TargetRow(i, locationId, score));
        }
        return rows;
    }

    private String buildLocationId(String datasetName, int rank) {
        int base;
        switch (datasetName) {
            case "Dataset B":
                base = 101;
                break;
            case "Dataset C":
                base = 201;
                break;
            case "Dataset A":
            default:
                base = 1;
                break;
        }
        return String.format("L%04d", base + rank - 1);
    }

    public List<String> getDatasetNames() {
        return List.of("Dataset A", "Dataset B", "Dataset C");
    }

    public Map<String, Long> getRuntimeData(String datasetName) {
        return runtimeData.getOrDefault(datasetName, Map.of());
    }

    public Map<String, Map<String, Long>> getAllRuntimeData() {
        return runtimeData;
    }

    public ObservableList<TargetRow> getTopTargets(String datasetName) {
        return topTargets.getOrDefault(datasetName, FXCollections.observableArrayList());
    }

    public String getFastestAlgorithm(String datasetName) {
        return fastestAlgorithms.getOrDefault(datasetName, "N/A");
    }

    public String getSelectedTargetRange(String datasetName) {
        return selectedTargetRanges.getOrDefault(datasetName, "N/A");
    }

    public String getConsistencyStatus(String datasetName) {
        return consistency.getOrDefault(datasetName, "Unknown");
    }

    public String getConsistencyNote(String datasetName) {
        return consistencyNotes.getOrDefault(datasetName, "No consistency detail.");
    }

    public String getDataProperty(String datasetName) {
        return dataProperty.getOrDefault(datasetName, "Unknown");
    }

    public String getDataPropertyNote(String datasetName) {
        return dataPropertyNote.getOrDefault(datasetName, "No data property detail.");
    }

    public String getAlgorithmInsight(String datasetName) {
        return insights.getOrDefault(datasetName, "No insight available.");
    }

    public long getRuntimeForAlgorithm(String datasetName, String algorithm) {
        return getRuntimeData(datasetName).getOrDefault(algorithm, 0L);
    }

    public static class TargetRow {
        private final int rank;
        private final String locationId;
        private final double priorityScore;

        public TargetRow(int rank, String locationId, double priorityScore) {
            this.rank = rank;
            this.locationId = locationId;
            this.priorityScore = priorityScore;
        }

        public int getRank() {
            return rank;
        }

        public String getLocationId() {
            return locationId;
        }

        public double getPriorityScore() {
            return priorityScore;
        }
    }
}
