package visualization.taskb;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;

import java.util.ArrayList;
import java.util.List;

/**
 * Route visualization using explicit node and line drawing.
 */
public class RouteVisualizationView extends VBox {
    private static final double PANE_HEIGHT = 200;
    private static final double SIDE_PADDING = 34;
    private static final double TOP_PADDING = 14;
    private static final double BOTTOM_PADDING = 36;
    private static final double BASE_GAP_X = 94;
    private static final double BASE_GAP_Y = 58;
    private static final double BASE_RADIUS = 11;
    private static final double BASE_STROKE = 3;
    private static final double BASE_FONT = 11;
    private static final double LABEL_OFFSET = 14;
    private static final double LABEL_HEIGHT = 13;
    private static final double BASE_LABEL_WIDTH = 42;
    private static final double UPWARD_BIAS = 16;

    private final Pane canvas;
    private final Rectangle clipRect;
    private TaskBResultAdapter.RouteCase currentCase;

    public RouteVisualizationView() {
        getStyleClass().addAll("card", "taskb-route-card");
        setSpacing(10);
        attachSelfClip();

        Label title = new Label("Route Visualization");
        title.getStyleClass().add("page-subtitle");
        title.setStyle("-fx-font-weight: 700;");
        HBox titleRow = new HBox(14);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        titleRow.getChildren().addAll(title, spacer, legend());

        canvas = new Pane();
        canvas.setPrefHeight(PANE_HEIGHT);
        canvas.setMinHeight(PANE_HEIGHT);
        canvas.setMaxHeight(PANE_HEIGHT);
        canvas.prefWidthProperty().bind(widthProperty().subtract(32));

        clipRect = new Rectangle();
        clipRect.widthProperty().bind(canvas.widthProperty());
        clipRect.heightProperty().bind(canvas.heightProperty());
        canvas.setClip(clipRect);

        canvas.widthProperty().addListener((obs, oldV, newV) -> redraw());

        Label pathHint = new Label("Same case: Dijkstra / A* / IDA* produce the same node order and route.");
        pathHint.getStyleClass().add("summary-subtitle");
        pathHint.setTranslateY(-4);
        getChildren().addAll(titleRow, canvas, pathHint);
    }

    private void attachSelfClip() {
        Rectangle selfClip = new Rectangle();
        selfClip.widthProperty().bind(widthProperty());
        selfClip.heightProperty().bind(heightProperty());
        setClip(selfClip);
    }

    public void update(TaskBResultAdapter.RouteCase routeCase) {
        currentCase = routeCase;
        redraw();
    }

    private void redraw() {
        canvas.getChildren().clear();
        if (currentCase == null) {
            return;
        }
        List<String> path = currentCase.pathNodes();
        if (path == null || path.isEmpty()) {
            return;
        }

        double width = Math.max(260, canvas.getWidth());
        double height = Math.max(180, canvas.getHeight());
        int count = path.size();

        double availableW = Math.max(120, width - 2 * SIDE_PADDING);
        double availableH = Math.max(80, height - TOP_PADDING - BOTTOM_PADDING);

        int bestCols = 1;
        int bestRows = count;
        double bestScale = 0.0;
        for (int cols = 1; cols <= count; cols++) {
            int rows = (int) Math.ceil((double) count / cols);
            double reqW = (Math.max(1, cols) - 1) * BASE_GAP_X + 2 * BASE_RADIUS;
            double reqH = (rows - 1) * BASE_GAP_Y + 2 * BASE_RADIUS + LABEL_OFFSET + LABEL_HEIGHT;
            double scale = Math.min(1.0, Math.min(availableW / reqW, availableH / reqH));
            if (scale > bestScale + 1e-9 || (Math.abs(scale - bestScale) < 1e-9 && cols > bestCols)) {
                bestScale = scale;
                bestCols = cols;
                bestRows = rows;
            }
        }

        double scale = Math.max(0.35, bestScale);
        int columns = bestCols;
        int rows = bestRows;
        double radius = BASE_RADIUS * scale;
        double gapXBase = BASE_GAP_X * scale;
        double gapY = BASE_GAP_Y * scale;
        double labelOffset = LABEL_OFFSET * scale;
        double labelWidth = BASE_LABEL_WIDTH * scale;
        double usedHeight = (rows - 1) * gapY + 2 * radius + labelOffset + LABEL_HEIGHT;
        double startY = TOP_PADDING + Math.max(0, (availableH - usedHeight) / 2.0) + radius - UPWARD_BIAS;

        double usedWidth = Math.min(columns, count) <= 1 ? (2 * radius + labelWidth)
                : ((Math.min(columns, count) - 1) * gapXBase + Math.max(2 * radius, labelWidth));
        double fitX = availableW / Math.max(1.0, usedWidth);
        double fitY = availableH / Math.max(1.0, usedHeight);
        double fit = Math.min(1.0, Math.min(fitX, fitY));
        if (fit < 1.0) {
            scale *= fit;
            radius = BASE_RADIUS * scale;
            gapXBase = BASE_GAP_X * scale;
            gapY = BASE_GAP_Y * scale;
            labelOffset = LABEL_OFFSET * scale;
            labelWidth = BASE_LABEL_WIDTH * scale;
            usedHeight = (rows - 1) * gapY + 2 * radius + labelOffset + LABEL_HEIGHT;
            startY = TOP_PADDING + Math.max(0, (availableH - usedHeight) / 2.0) + radius - UPWARD_BIAS;
        }

        double stroke = Math.max(1.2, BASE_STROKE * scale);
        double fontSize = Math.max(7.0, BASE_FONT * scale);

        List<double[]> points = new ArrayList<>();
        int index = 0;
        for (int row = 0; row < rows; row++) {
            int rowCount = Math.min(columns, count - index);
            double rowUsedWidth = (rowCount - 1) * gapXBase;
            double rowStartX = SIDE_PADDING + (availableW - rowUsedWidth) / 2.0;
            boolean reverse = row % 2 == 1;
            double y = startY + row * gapY;

            for (int col = 0; col < rowCount; col++) {
                double x = reverse ? (rowStartX + rowUsedWidth - col * gapXBase) : (rowStartX + col * gapXBase);
                points.add(new double[]{x, y});
                index++;
            }
        }

        // Final vertical bound correction: keep every node/label inside route canvas.
        double minY = Double.POSITIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        for (double[] p : points) {
            minY = Math.min(minY, p[1] - radius);
            maxY = Math.max(maxY, p[1] + labelOffset + LABEL_HEIGHT);
        }
        double shiftY = 0;
        if (maxY > height - 2) {
            shiftY -= (maxY - (height - 2));
        }
        if (minY + shiftY < 2) {
            shiftY += (2 - (minY + shiftY));
        }
        if (Math.abs(shiftY) > 0.01) {
            for (double[] p : points) {
                p[1] += shiftY;
            }
        }

        for (int i = 0; i < points.size() - 1; i++) {
            double[] a = points.get(i);
            double[] b = points.get(i + 1);
            Line link = new Line(a[0], a[1], b[0], b[1]);
            link.setStroke(Color.web("#2e65d3"));
            link.setStrokeWidth(stroke);
            canvas.getChildren().add(link);
        }

        for (int i = 0; i < path.size(); i++) {
            String nodeId = path.get(i);
            double x = points.get(i)[0];
            double y = points.get(i)[1];

            Circle circle = new Circle(x, y, radius);
            circle.setStrokeWidth(Math.max(1.4, 2 * scale));
            if (i == 0) {
                circle.setFill(Color.web("#45c16f"));
                circle.setStroke(Color.web("#2e9b54"));
            } else if (i == path.size() - 1) {
                circle.setFill(Color.web("#ff6b6b"));
                circle.setStroke(Color.web("#e44747"));
            } else if (currentCase.waypoints().contains(nodeId)) {
                circle.setFill(Color.web("#8b79ff"));
                circle.setStroke(Color.web("#6d5df6"));
            } else {
                circle.setFill(Color.web("#f5a441"));
                circle.setStroke(Color.web("#e08c21"));
            }

            Label idLabel = new Label(nodeId);
            idLabel.setMinWidth(labelWidth);
            idLabel.setPrefWidth(labelWidth);
            idLabel.setMaxWidth(labelWidth);
            idLabel.setAlignment(Pos.CENTER);
            idLabel.setLayoutX(x - labelWidth / 2.0);
            idLabel.setLayoutY(y + labelOffset);
            idLabel.setStyle("-fx-font-size: " + String.format("%.1f", fontSize) + "px; -fx-font-weight: 700; -fx-text-fill: #1f2937;");

            canvas.getChildren().addAll(circle, idLabel);
        }
    }

    private HBox legend() {
        HBox legend = new HBox(18);
        legend.setAlignment(Pos.CENTER_LEFT);
        legend.setTranslateY(0);

        legend.getChildren().addAll(
                legendItem("#45c16f", "Start"),
                legendItem("#ff6b6b", "End"),
                legendItem("#8b79ff", "Waypoint"),
                legendItem("#f5a441", "Node")
        );
        return legend;
    }

    private HBox legendItem(String color, String text) {
        Circle dot = new Circle(5, Color.web(color));
        Label label = new Label(text);
        label.getStyleClass().add("summary-subtitle");
        return new HBox(6, dot, label);
    }
}
