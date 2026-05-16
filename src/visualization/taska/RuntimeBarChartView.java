package visualization.taska;

import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Lightweight runtime bars for Task A.
 */
public class RuntimeBarChartView extends VBox {
    private static final double MAX_BAR_WIDTH = 260;

    private final Map<String, RuntimeRow> rows;

    public RuntimeBarChartView() {
        setSpacing(12);
        getStyleClass().addAll("card", "chart-card");
        setMaxHeight(Region.USE_PREF_SIZE);

        Label title = new Label("Runtime Comparison");
        title.getStyleClass().addAll("summary-title", "card-title");

        Label subtitle = new Label("(nanoseconds)");
        subtitle.getStyleClass().add("summary-subtitle");
        HBox titleRow = new HBox(8, title, subtitle);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        rows = new LinkedHashMap<>();
        rows.put("Bubble Sort", new RuntimeRow("Bubble Sort", "runtime-bar-blue"));
        rows.put("Quick Sort", new RuntimeRow("Quick Sort", "runtime-bar-blue"));
        rows.put("Merge Sort", new RuntimeRow("Merge Sort", "runtime-bar-purple"));

        VBox rowContainer = new VBox(10);
        rowContainer.getChildren().addAll(rows.values());

        Label legend = new Label("* Shortest runtime (best performance)");
        legend.getStyleClass().add("summary-subtitle");

        getChildren().addAll(titleRow, rowContainer, legend);
    }

    public void updateData(Map<String, Long> runtimeData) {
        if (runtimeData == null || runtimeData.isEmpty()) {
            return;
        }

        long max = 1;
        long min = Long.MAX_VALUE;
        String fastest = "";
        for (Map.Entry<String, Long> entry : runtimeData.entrySet()) {
            long value = Math.max(entry.getValue(), 0L);
            if (value > max) {
                max = value;
            }
            if (value < min) {
                min = value;
                fastest = entry.getKey();
            }
        }

        NumberFormat formatter = NumberFormat.getIntegerInstance(Locale.US);
        for (Map.Entry<String, RuntimeRow> entry : rows.entrySet()) {
            String algorithm = entry.getKey();
            RuntimeRow row = entry.getValue();
            long value = runtimeData.getOrDefault(algorithm, 0L);
            row.setRuntimeText(formatter.format(value) + " ns");
            row.setFastest(algorithm.equals(fastest));

            double ratio = (double) value / (double) max;
            double targetWidth = Math.max(8, ratio * MAX_BAR_WIDTH);
            row.animateBar(targetWidth);
        }
    }

    private static class RuntimeRow extends HBox {
        private final Label name;
        private final Region bar;
        private final Label value;

        RuntimeRow(String algorithm, String barClass) {
            setAlignment(Pos.CENTER_LEFT);
            setSpacing(10);
            getStyleClass().add("runtime-row");

            name = new Label(algorithm);
            name.setMinWidth(95);

            bar = new Region();
            bar.setPrefHeight(14);
            bar.setMinHeight(14);
            bar.setMaxHeight(14);
            bar.setPrefWidth(8);
            bar.getStyleClass().add(barClass);

            HBox barBox = new HBox();
            barBox.setAlignment(Pos.CENTER_LEFT);
            barBox.getStyleClass().add("runtime-track");
            barBox.setPrefHeight(14);
            barBox.setMinHeight(14);
            barBox.setMaxHeight(14);
            HBox.setHgrow(barBox, Priority.ALWAYS);
            barBox.getChildren().add(bar);

            value = new Label("0 ns");
            value.getStyleClass().add("summary-subtitle");
            value.setMinWidth(90);
            value.setAlignment(Pos.CENTER_RIGHT);

            getChildren().addAll(name, barBox, value);
        }

        void setRuntimeText(String text) {
            value.setText(text);
        }

        void animateBar(double targetWidth) {
            Timeline animation = new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(bar.prefWidthProperty(), 0)),
                    new KeyFrame(Duration.millis(380), new KeyValue(bar.prefWidthProperty(), targetWidth))
            );
            animation.play();
        }

        void setFastest(boolean fastest) {
            if (fastest) {
                name.getStyleClass().add("runtime-best");
                bar.getStyleClass().remove("runtime-bar-blue");
                if (!bar.getStyleClass().contains("runtime-bar-purple")) {
                    bar.getStyleClass().add("runtime-bar-purple");
                }
            } else {
                name.getStyleClass().remove("runtime-best");
                bar.getStyleClass().remove("runtime-bar-purple");
                if (!bar.getStyleClass().contains("runtime-bar-blue")) {
                    bar.getStyleClass().add("runtime-bar-blue");
                }
            }
        }
    }
}
