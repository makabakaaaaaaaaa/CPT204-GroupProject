package visualization.taska;

import java.text.NumberFormat;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import io.CandidateDataLoader;
import model.CandidateLocation;
import sorting.BubbleSorter;
import sorting.MergeSorter;
import sorting.QuickSorter;
import sorting.SortBenchmark;
import sorting.SortResult;
import visualization.common.AnimationUtils;

/**
 * Task A visualization dashboard page.
 */
public class TaskADashboardView extends BorderPane {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final TaskAResultAdapter adapter;
    private final ComboBox<String> datasetSelector;

    private final RuntimeBarChartView runtimeBarChartView;
    private final TopTargetsTableView topTargetsTableView;
    private final RuntimeOverviewAcrossDatasetsView runtimeOverviewView;

    private final HBox chartAndTableRow;
    private final Button runBenchmarkButton;
    private final Label hintLabel;

    public TaskADashboardView(Runnable onBackHome, TaskAResultAdapter adapter) {
        this.adapter = adapter;

        getStyleClass().addAll("root-dark", "content-root", "taska-page");
        setPadding(new Insets(34, 36, 24, 36));

        VBox page = new VBox(24);

        HBox header = new HBox(14);
        Label title = new Label("Task A - Sorting Evaluation");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label("Runtime comparison, selected targets, and consistency checking");
        subtitle.getStyleClass().add("page-subtitle");
        subtitle.setWrapText(false);

        HBox.setHgrow(title, Priority.NEVER);
        HBox.setHgrow(subtitle, Priority.ALWAYS);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getChildren().addAll(title, subtitle);

        HBox datasetRow = new HBox(10);
        datasetRow.setAlignment(Pos.CENTER_LEFT);
        Label datasetLabel = new Label("Dataset:");
        datasetLabel.getStyleClass().add("summary-title");

        datasetSelector = new ComboBox<>(FXCollections.observableArrayList(adapter.getDatasetNames()));
        datasetSelector.setValue("Dataset A");
        datasetSelector.getStyleClass().add("dataset-combo");

        runBenchmarkButton = new Button("Run Benchmark");
        runBenchmarkButton.getStyleClass().add("primary-button");
        runBenchmarkButton.setOnAction(event -> runLiveBenchmarkAndRefresh());

        hintLabel = new Label("Run Benchmark to measure runtime and refresh the A/B/C overview for algorithm comparison.");
        hintLabel.getStyleClass().add("hint-inline");
        datasetRow.getChildren().addAll(datasetLabel, datasetSelector, runBenchmarkButton, hintLabel);

        runtimeBarChartView = new RuntimeBarChartView();
        topTargetsTableView = new TopTargetsTableView();
        topTargetsTableView.setPrefWidth(420);
        topTargetsTableView.setMaxWidth(420);
        topTargetsTableView.setPrefHeight(165);
        topTargetsTableView.setMaxHeight(165);

        chartAndTableRow = new HBox(22, runtimeBarChartView, topTargetsTableView);
        chartAndTableRow.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(runtimeBarChartView, Priority.ALWAYS);
        HBox.setHgrow(topTargetsTableView, Priority.NEVER);

        runtimeOverviewView = new RuntimeOverviewAcrossDatasetsView();
        HBox.setHgrow(runtimeOverviewView, Priority.ALWAYS);

        page.getChildren().addAll(
                header,
                datasetRow,
                chartAndTableRow,
                runtimeOverviewView
        );

        setCenter(page);

        datasetSelector.setOnAction(event -> refreshDataset());
        refreshDataset();
    }

    private void refreshDataset() {
        String dataset = datasetSelector.getValue();
        if (dataset == null) {
            return;
        }

        runtimeBarChartView.updateData(adapter.getRuntimeData(dataset));
        runtimeBarChartView.setLastRunText("Last run: preset data");
        topTargetsTableView.updateRows(adapter.getTopTargets(dataset));
        runtimeOverviewView.update(adapter.getAllRuntimeData());

        AnimationUtils.fadeIn(chartAndTableRow);
        AnimationUtils.fadeIn(runtimeOverviewView);
        AnimationUtils.fadeIn(hintLabel);
    }

    private void runLiveBenchmarkAndRefresh() {
        String dataset = datasetSelector.getValue();
        if (dataset == null) {
            return;
        }

        runBenchmarkButton.setDisable(true);
        runBenchmarkButton.setText("Running...");

        try {
            Map<String, Map<String, Long>> allRuntimeData = runAllDatasetsBenchmark();
            Map<String, Long> runtimeData = allRuntimeData.getOrDefault(dataset, Map.of());

            List<CandidateLocation> selectedTopTen = computeTopTenWithQuickSorter(dataset);

            runtimeBarChartView.updateData(runtimeData);
            runtimeBarChartView.setLastRunText("Last run: " + LocalTime.now().format(TIME_FORMATTER));
            topTargetsTableView.updateRows(toTargetRows(selectedTopTen));
            runtimeOverviewView.update(allRuntimeData);

            AnimationUtils.fadeIn(chartAndTableRow);
            AnimationUtils.fadeIn(runtimeOverviewView);
        } finally {
            runBenchmarkButton.setText("Run Benchmark");
            runBenchmarkButton.setDisable(false);
        }
    }

    private Map<String, Map<String, Long>> runAllDatasetsBenchmark() {
        Map<String, Map<String, Long>> results = new LinkedHashMap<>();
        for (String dataset : adapter.getDatasetNames()) {
            List<CandidateLocation> source = loadDataset(dataset);
            SortBenchmark benchmark = new SortBenchmark();
            SortResult bubble = benchmark.measureRuntime(datasetCode(dataset), "Bubble Sort", new BubbleSorter(), source);
            SortResult quick = benchmark.measureRuntime(datasetCode(dataset), "Quick Sort", new QuickSorter(), source);
            SortResult merge = benchmark.measureRuntime(datasetCode(dataset), "Merge Sort", new MergeSorter(), source);

            Map<String, Long> runtimeData = new LinkedHashMap<>();
            runtimeData.put("Bubble Sort", bubble.getRuntime());
            runtimeData.put("Quick Sort", quick.getRuntime());
            runtimeData.put("Merge Sort", merge.getRuntime());
            results.put(dataset, runtimeData);
        }
        return results;
    }

    private List<CandidateLocation> computeTopTenWithQuickSorter(String dataset) {
        List<CandidateLocation> source = loadDataset(dataset);
        SortBenchmark benchmark = new SortBenchmark();
        SortResult quick = benchmark.measureRuntime(datasetCode(dataset), "Quick Sort", new QuickSorter(), source);
        return quick.getTopTenLocations();
    }

    private List<CandidateLocation> loadDataset(String dataset) {
        CandidateDataLoader loader = new CandidateDataLoader();
        switch (dataset) {
            case "Dataset B":
                return loader.readCandidatesB();
            case "Dataset C":
                return loader.readCandidatesC();
            case "Dataset A":
            default:
                return loader.readCandidatesA();
        }
    }

    private String datasetCode(String dataset) {
        switch (dataset) {
            case "Dataset B":
                return "B";
            case "Dataset C":
                return "C";
            case "Dataset A":
            default:
                return "A";
        }
    }

    private ObservableList<TaskAResultAdapter.TargetRow> toTargetRows(List<CandidateLocation> topTen) {
        ObservableList<TaskAResultAdapter.TargetRow> rows = FXCollections.observableArrayList();
        if (topTen == null) {
            return rows;
        }
        for (int i = 0; i < topTen.size(); i++) {
            CandidateLocation item = topTen.get(i);
            rows.add(new TaskAResultAdapter.TargetRow(i + 1, item.getLocationId(), item.getPriorityScore()));
        }
        return rows;
    }
}
