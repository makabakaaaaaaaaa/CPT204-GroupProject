package visualization.taska;

import java.text.NumberFormat;
import java.util.Locale;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import visualization.common.AnimationUtils;

/**
 * Task A visualization dashboard page.
 */
public class TaskADashboardView extends BorderPane {
    private final TaskAResultAdapter adapter;
    private final ComboBox<String> datasetSelector;

    private final RuntimeBarChartView runtimeBarChartView;
    private final TopTargetsTableView topTargetsTableView;
    private final AlgorithmInsightView algorithmInsightView;

    private final Label fastestValue;
    private final Label fastestSubValue;
    private final Label targetsValue;
    private final Label targetsSubValue;
    private final Label consistencyValue;
    private final Label consistencySubValue;
    private final Label dataPropertyValue;
    private final Label dataPropertySubValue;

    private final HBox summaryRow;
    private final HBox chartAndTableRow;
    private final HBox methodAndRecommendationRow;
    private final Label hintLabel;

    public TaskADashboardView(Runnable onBackHome, TaskAResultAdapter adapter) {
        this.adapter = adapter;

        getStyleClass().addAll("root-dark", "content-root", "taska-page");
        setPadding(new Insets(34, 36, 24, 36));

        VBox page = new VBox(24);

        HBox header = new HBox(14);
        VBox titleBox = new VBox(8);
        Label title = new Label("Task A - Sorting Evaluation");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label("Runtime comparison, selected targets, and consistency checking");
        subtitle.getStyleClass().add("page-subtitle");
        titleBox.getChildren().addAll(title, subtitle);

        HBox.setHgrow(titleBox, Priority.ALWAYS);
        header.getChildren().add(titleBox);

        HBox datasetRow = new HBox(10);
        datasetRow.setAlignment(Pos.CENTER_LEFT);
        Label datasetLabel = new Label("Dataset:");
        datasetLabel.getStyleClass().add("summary-title");

        datasetSelector = new ComboBox<>(FXCollections.observableArrayList(adapter.getDatasetNames()));
        datasetSelector.setValue("Dataset A");
        datasetSelector.getStyleClass().add("dataset-combo");
        hintLabel = new Label("Switch dataset to see how different data properties affect sorting algorithm performance.");
        hintLabel.getStyleClass().add("hint-inline");
        datasetRow.getChildren().addAll(datasetLabel, datasetSelector, hintLabel);

        summaryRow = new HBox(22);
        VBox fastestCard = createSummaryCard("Fastest Algorithm", "summary-accent-blue");
        fastestValue = createSummaryValue();
        fastestSubValue = createSummarySubValue();
        fastestCard.getChildren().addAll(fastestValue, fastestSubValue);

        VBox targetsCard = createSummaryCard("Selected Targets", "summary-accent-green");
        targetsValue = createSummaryValue();
        targetsSubValue = createSummarySubValue();
        targetsCard.getChildren().addAll(targetsValue, targetsSubValue);

        VBox consistencyCard = createSummaryCard("Consistency Check", "summary-accent-green");
        consistencyValue = createSummaryValue();
        consistencySubValue = createSummarySubValue();
        consistencyCard.getChildren().addAll(consistencyValue, consistencySubValue);

        VBox propertyCard = createSummaryCard("Data Property", "summary-accent-purple");
        dataPropertyValue = createSummaryValue();
        dataPropertySubValue = createSummarySubValue();
        propertyCard.getChildren().addAll(dataPropertyValue, dataPropertySubValue);

        summaryRow.getChildren().addAll(fastestCard, targetsCard, consistencyCard, propertyCard);
        HBox.setHgrow(fastestCard, Priority.ALWAYS);
        HBox.setHgrow(targetsCard, Priority.ALWAYS);
        HBox.setHgrow(consistencyCard, Priority.ALWAYS);
        HBox.setHgrow(propertyCard, Priority.ALWAYS);

        runtimeBarChartView = new RuntimeBarChartView();
        topTargetsTableView = new TopTargetsTableView();
        topTargetsTableView.setPrefWidth(420);
        topTargetsTableView.setMaxWidth(420);
        topTargetsTableView.setPrefHeight(160);
        topTargetsTableView.setMaxHeight(160);

        chartAndTableRow = new HBox(22, runtimeBarChartView, topTargetsTableView);
        chartAndTableRow.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(runtimeBarChartView, Priority.ALWAYS);
        HBox.setHgrow(topTargetsTableView, Priority.NEVER);

        algorithmInsightView = new AlgorithmInsightView();
        methodAndRecommendationRow = new HBox(22);
        VBox benchmarkCard = createBenchmarkMethodCard();
        VBox recommendationCard = createFinalRecommendationCard();
        methodAndRecommendationRow.getChildren().addAll(benchmarkCard, recommendationCard);
        HBox.setHgrow(benchmarkCard, Priority.ALWAYS);
        HBox.setHgrow(recommendationCard, Priority.ALWAYS);

        page.getChildren().addAll(
                header,
                datasetRow,
                summaryRow,
                chartAndTableRow,
                algorithmInsightView,
                methodAndRecommendationRow
        );

        ScrollPane scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        setCenter(scrollPane);

        datasetSelector.setOnAction(event -> refreshDataset());
        refreshDataset();
    }

    private VBox createSummaryCard(String titleText, String accentClass) {
        VBox card = new VBox(8);
        card.getStyleClass().addAll("card", "summary-card", accentClass);
        card.setPadding(new Insets(20));
        card.setMinHeight(110);
        card.setPrefHeight(110);

        Label title = new Label(titleText);
        title.getStyleClass().add("summary-title");
        card.getChildren().add(title);

        return card;
    }

    private Label createSummaryValue() {
        Label label = new Label();
        label.getStyleClass().add("summary-value");
        return label;
    }

    private Label createSummarySubValue() {
        Label label = new Label();
        label.getStyleClass().add("summary-subtitle");
        return label;
    }

    private VBox createBenchmarkMethodCard() {
        VBox card = new VBox(8);
        card.getStyleClass().addAll("card", "benchmark-card");

        Label title = new Label("Benchmark Method");
        title.getStyleClass().addAll("summary-title", "card-title", "info-card-title");

        Label line1 = new Label("• Runtime measured with System.nanoTime()");
        Label line2 = new Label("• 3 runs averaged");
        Label line3 = new Label("• Fresh copy used each run");
        Label line4 = new Label("• Display values rounded");
        Label note = new Label("Method used for clear and explainable results.");

        for (Label line : new Label[]{line1, line2, line3, line4}) {
            line.getStyleClass().add("info-card-body");
            line.setWrapText(true);
            line.setMaxWidth(Double.MAX_VALUE);
        }
        note.getStyleClass().add("info-card-muted");
        note.setWrapText(true);
        note.setMaxWidth(Double.MAX_VALUE);

        card.getChildren().addAll(title, line1, line2, line3, line4, note);
        return card;
    }

    private VBox createFinalRecommendationCard() {
        VBox card = new VBox(8);
        card.getStyleClass().addAll("card", "recommendation-card");

        Label title = new Label("Final Recommendation");
        title.getStyleClass().addAll("summary-title", "card-title", "info-card-title");

        Label preferred = new Label("Preferred Algorithm: Quick Sort");
        preferred.getStyleClass().add("info-card-main-value");

        Label reason = new Label(
                "Quick Sort has the best overall average runtime and is fastest on Dataset B and Dataset C."
        );
        reason.getStyleClass().add("info-card-body");
        reason.setWrapText(true);
        reason.setMaxWidth(Double.MAX_VALUE);

        Label tradeoff = new Label(
                "Trade-off: Merge Sort is more predictable, but Quick Sort shows better measured speed and uses less extra memory."
        );
        tradeoff.getStyleClass().add("info-card-muted");
        tradeoff.setWrapText(true);
        tradeoff.setMaxWidth(Double.MAX_VALUE);

        card.getChildren().addAll(title, preferred, reason, tradeoff);
        return card;
    }

    private void refreshDataset() {
        String dataset = datasetSelector.getValue();
        if (dataset == null) {
            return;
        }

        String fastest = adapter.getFastestAlgorithm(dataset);
        long fastestRuntime = adapter.getRuntimeForAlgorithm(dataset, fastest);
        String runtimeText = NumberFormat.getIntegerInstance(Locale.US).format(fastestRuntime) + " ns";

        fastestValue.setText(fastest);
        fastestSubValue.setText(runtimeText);

        targetsValue.setText(adapter.getSelectedTargetRange(dataset));
        targetsSubValue.setText("Top 10 locations selected");

        consistencyValue.setText("Passed".equalsIgnoreCase(adapter.getConsistencyStatus(dataset))
                ? "Passed"
                : adapter.getConsistencyStatus(dataset));
        consistencySubValue.setText(adapter.getConsistencyNote(dataset));

        dataPropertyValue.setText(adapter.getDataProperty(dataset));
        dataPropertySubValue.setText(adapter.getDataPropertyNote(dataset));

        runtimeBarChartView.updateData(adapter.getRuntimeData(dataset));
        topTargetsTableView.updateRows(adapter.getTopTargets(dataset));
        algorithmInsightView.update(dataset, fastest, adapter.getAlgorithmInsight(dataset));

        AnimationUtils.fadeIn(summaryRow);
        AnimationUtils.fadeIn(chartAndTableRow);
        AnimationUtils.fadeIn(algorithmInsightView);
        AnimationUtils.fadeIn(hintLabel);
    }
}
