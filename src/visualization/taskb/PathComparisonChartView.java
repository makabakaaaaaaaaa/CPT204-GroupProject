package visualization.taskb;

import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.chart.BarChart;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

import java.util.Map;

/**
 * Bar chart for runtime comparison between algorithms for one selected case.
 */
public class PathComparisonChartView extends VBox {
    private final Label title;
    private final XYChart.Series<String, Number> series;

    public PathComparisonChartView() {
        getStyleClass().addAll("card", "overview-card", "chart-card");
        setSpacing(10);
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);

        title = new Label("Runtime Comparison (Case 1)");
        title.getStyleClass().add("page-subtitle");
        title.setStyle("-fx-font-weight: 700;");

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Runtime (ms)");

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setCategoryGap(24);
        chart.setBarGap(8);
        chart.setPrefHeight(220);

        series = new XYChart.Series<>();
        chart.getData().add(series);

        getChildren().addAll(title, chart);
        VBox.setVgrow(chart, Priority.ALWAYS);
    }

    public void update(String caseName, Map<String, Long> data) {
        title.setText("Runtime Comparison (" + caseName + ")");
        series.getData().clear();
        for (Map.Entry<String, Long> entry : data.entrySet()) {
            double runtimeMs = entry.getValue() / 1_000_000.0;
            series.getData().add(new XYChart.Data<>(entry.getKey(), runtimeMs));
        }
    }
}
