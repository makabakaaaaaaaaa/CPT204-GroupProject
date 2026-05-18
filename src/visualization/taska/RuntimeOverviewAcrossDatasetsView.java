package visualization.taska;

import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Overview card for runtime comparison across Dataset A/B/C.
 */
public class RuntimeOverviewAcrossDatasetsView extends VBox {
    private static final double NS_TO_MS = 1_000_000.0;
    private static final List<String> DATASETS = List.of("Dataset A", "Dataset B", "Dataset C");
    private static final List<String> ALGORITHMS = List.of("Bubble Sort", "Quick Sort", "Merge Sort");

    private final NumberFormat formatter = NumberFormat.getNumberInstance(Locale.US);
    private final BarChart<String, Number> chart;
    private final GridPane table;
    private final Map<String, Map<String, Label>> tableCells;

    public RuntimeOverviewAcrossDatasetsView() {
        setSpacing(12);
        setPadding(new Insets(18));
        setPrefHeight(255);
        setMinHeight(240);
        setMaxHeight(270);
        getStyleClass().addAll("card", "overview-card");

        Label title = new Label("Runtime Overview Across Datasets");
        title.getStyleClass().addAll("summary-title", "card-title");
        Label subtitle = new Label("(ms)");
        subtitle.getStyleClass().add("summary-subtitle");

        HBox legendRow = new HBox(14,
                legendItem("Bubble Sort", "legend-bubble"),
                legendItem("Quick Sort", "legend-quick"),
                legendItem("Merge Sort", "legend-merge")
        );
        legendRow.getStyleClass().add("overview-legend-row");
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox titleRow = new HBox(6, title, subtitle, headerSpacer, legendRow);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.getCategories().addAll(DATASETS);
        NumberAxis yAxis = new NumberAxis();
        yAxis.setForceZeroInRange(true);
        yAxis.setAutoRanging(true);

        chart = new BarChart<>(xAxis, yAxis);
        chart.setAnimated(false);
        chart.setLegendVisible(false);
        chart.setLegendSide(Side.TOP);
        chart.setCategoryGap(26);
        chart.setBarGap(5);
        chart.setPrefHeight(155);
        chart.setMaxHeight(155);
        chart.getStyleClass().add("overview-chart");

        VBox chartPane = new VBox(8, chart);
        HBox.setHgrow(chartPane, Priority.ALWAYS);
        chartPane.getStyleClass().add("overview-left");

        Label tableTitle = new Label("Average Runtime");
        tableTitle.getStyleClass().addAll("summary-title", "card-title");
        Label tableSubtitle = new Label("(ms)");
        tableSubtitle.getStyleClass().add("summary-subtitle");
        HBox tableTitleRow = new HBox(6, tableTitle, tableSubtitle);
        tableTitleRow.setAlignment(Pos.CENTER_LEFT);

        table = new GridPane();
        table.getStyleClass().add("overview-runtime-table");
        table.setMaxWidth(Double.MAX_VALUE);

        tableCells = new LinkedHashMap<>();
        buildTableShell();

        Label lowerIsBetter = new Label("Lower is better");
        lowerIsBetter.getStyleClass().addAll("summary-subtitle", "overview-note");
        HBox noteRow = new HBox(lowerIsBetter);
        noteRow.setAlignment(Pos.CENTER_RIGHT);

        VBox rightPane = new VBox(8, tableTitleRow, table, noteRow);
        rightPane.getStyleClass().add("overview-right");
        rightPane.setPrefWidth(410);
        rightPane.setMaxWidth(440);
        HBox.setHgrow(rightPane, Priority.NEVER);

        Region divider = new Region();
        divider.getStyleClass().add("overview-divider");
        divider.setPrefWidth(1);
        divider.setMinWidth(1);
        divider.setMaxWidth(1);
        divider.setPrefHeight(190);

        Label methodNote = new Label("Comparison scheme: nanoTime(), 3-run average; fresh copy per run; rounded to ms.");
        methodNote.getStyleClass().addAll("summary-subtitle", "overview-method-note");
        methodNote.setWrapText(true);
        methodNote.setMaxWidth(Double.MAX_VALUE);
        chartPane.getChildren().add(methodNote);

        HBox contentRow = new HBox(16, chartPane, divider, rightPane);
        contentRow.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(contentRow, Priority.ALWAYS);

        getChildren().addAll(titleRow, contentRow);
        formatter.setMinimumFractionDigits(3);
        formatter.setMaximumFractionDigits(3);
    }

    private HBox legendItem(String text, String dotClass) {
        Region dot = new Region();
        dot.getStyleClass().addAll("overview-legend-dot", dotClass);
        dot.setPrefSize(10, 10);
        dot.setMinSize(10, 10);
        dot.setMaxSize(10, 10);

        Label label = new Label(text);
        label.getStyleClass().add("summary-subtitle");
        HBox box = new HBox(6, dot, label);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    public void update(Map<String, Map<String, Long>> allRuntimeData) {
        if (allRuntimeData == null || allRuntimeData.isEmpty()) {
            return;
        }
        updateChart(allRuntimeData);
        updateTable(allRuntimeData);
    }

    private void buildTableShell() {
        table.getChildren().clear();
        table.getColumnConstraints().clear();
        tableCells.clear();

        for (int i = 0; i < 4; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(25);
            cc.setHgrow(Priority.ALWAYS);
            cc.setFillWidth(true);
            table.getColumnConstraints().add(cc);
        }

        addHeader(0, 0, "Algorithm");
        addHeader(1, 0, "Dataset A");
        addHeader(2, 0, "Dataset B");
        addHeader(3, 0, "Dataset C");

        for (int r = 0; r < ALGORITHMS.size(); r++) {
            String algorithm = ALGORITHMS.get(r);
            int row = r + 1;
            addCell(0, row, algorithm, true);
            Map<String, Label> datasetCells = new LinkedHashMap<>();
            for (int c = 0; c < DATASETS.size(); c++) {
                String dataset = DATASETS.get(c);
                Label cell = addCell(c + 1, row, "-", false);
                datasetCells.put(dataset, cell);
            }
            tableCells.put(algorithm, datasetCells);
        }
    }

    private void updateChart(Map<String, Map<String, Long>> allRuntimeData) {
        chart.getData().clear();

        for (String algorithm : ALGORITHMS) {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(algorithm);

            for (String dataset : DATASETS) {
                long value = allRuntimeData.getOrDefault(dataset, Map.of()).getOrDefault(algorithm, 0L);
                double valueMs = value / NS_TO_MS;
                XYChart.Data<String, Number> dataPoint = new XYChart.Data<>(dataset, valueMs);
                series.getData().add(dataPoint);
            }
            chart.getData().add(series);
        }
    }

    private void updateTable(Map<String, Map<String, Long>> allRuntimeData) {
        for (String algorithm : ALGORITHMS) {
            Map<String, Label> row = tableCells.get(algorithm);
            for (String dataset : DATASETS) {
                long value = allRuntimeData.getOrDefault(dataset, Map.of()).getOrDefault(algorithm, 0L);
                double valueMs = value / NS_TO_MS;
                row.get(dataset).setText(formatter.format(valueMs));
            }
        }
    }

    private void addHeader(int col, int row, String text) {
        Label label = addCell(col, row, text, true);
        label.getStyleClass().add("overview-header-cell");
    }

    private Label addCell(int col, int row, String text, boolean bold) {
        Label label = new Label(text);
        label.getStyleClass().add("overview-table-cell");
        if (bold) {
            label.getStyleClass().add("overview-table-cell-bold");
        }
        label.setMaxWidth(Double.MAX_VALUE);
        label.setPadding(new Insets(8, 10, 8, 10));
        table.add(label, col, row);
        return label;
    }
}
