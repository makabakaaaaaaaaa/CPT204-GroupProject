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
 * Bar chart for case cost comparison.
 */
public class PathComparisonChartView extends VBox {
    private final XYChart.Series<String, Number> series;

    public PathComparisonChartView() {
        getStyleClass().addAll("card", "overview-card", "chart-card");
        setSpacing(10);
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);

        Label title = new Label("Path Comparison Across Cases (Total Cost)");
        title.getStyleClass().add("page-subtitle");

        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Total Cost");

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

    public void update(Map<String, Double> data) {
        series.getData().clear();
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
    }
}
