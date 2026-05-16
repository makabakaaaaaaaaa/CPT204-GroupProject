package visualization.taska;

import javafx.geometry.Pos;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Insight section for dataset behavior and complexity reference.
 */
public class AlgorithmInsightView extends VBox {
    private final Label selectedDataset;
    private final Label fastestAlgorithm;
    private final Label insight;

    public AlgorithmInsightView() {
        setSpacing(12);
        getStyleClass().addAll("card", "insight-card");

        VBox leftColumn = new VBox(8);
        leftColumn.getStyleClass().add("insight-column");
        Label leftTitle = new Label("Algorithm Insight");
        leftTitle.getStyleClass().addAll("summary-title", "card-title");

        selectedDataset = new Label();
        fastestAlgorithm = new Label();
        selectedDataset.getStyleClass().addAll("summary-subtitle", "insight-key");
        fastestAlgorithm.getStyleClass().addAll("summary-subtitle", "insight-key");
        selectedDataset.setWrapText(true);
        fastestAlgorithm.setWrapText(true);
        selectedDataset.setMaxWidth(Double.MAX_VALUE);
        fastestAlgorithm.setMaxWidth(Double.MAX_VALUE);
        selectedDataset.setTextOverrun(OverrunStyle.CLIP);
        fastestAlgorithm.setTextOverrun(OverrunStyle.CLIP);

        insight = new Label();
        insight.setWrapText(true);
        insight.setMaxWidth(Double.MAX_VALUE);
        insight.setTextOverrun(OverrunStyle.CLIP);

        HBox metaRow = new HBox(24, selectedDataset, fastestAlgorithm);
        metaRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(selectedDataset, Priority.ALWAYS);
        HBox.setHgrow(fastestAlgorithm, Priority.ALWAYS);

        Region leftSpacer = new Region();
        VBox.setVgrow(leftSpacer, Priority.ALWAYS);
        leftColumn.getChildren().addAll(leftTitle, metaRow, insight, leftSpacer);

        VBox rightColumn = new VBox(8);
        rightColumn.setAlignment(Pos.TOP_LEFT);
        rightColumn.getStyleClass().add("insight-column");

        Label complexityTitle = new Label("Algorithm Complexity Reference");
        complexityTitle.getStyleClass().addAll("summary-title", "card-title");

        Label c1 = new Label("- Bubble Sort: O(n^2) time, O(1) space");
        Label c2 = new Label("- Quick Sort: Avg. O(n log n) time, Worst O(n^2) time, O(log n) space average");
        Label c3 = new Label("- Merge Sort: O(n log n) time, O(n) space");
        c1.setWrapText(true);
        c2.setWrapText(true);
        c3.setWrapText(true);
        c1.setMaxWidth(Double.MAX_VALUE);
        c2.setMaxWidth(Double.MAX_VALUE);
        c3.setMaxWidth(Double.MAX_VALUE);
        c1.setTextOverrun(OverrunStyle.CLIP);
        c2.setTextOverrun(OverrunStyle.CLIP);
        c3.setTextOverrun(OverrunStyle.CLIP);

        Region rightSpacer = new Region();
        VBox.setVgrow(rightSpacer, Priority.ALWAYS);
        rightColumn.getChildren().addAll(complexityTitle, c1, c2, c3, rightSpacer);

        HBox columns = new HBox(24, leftColumn, rightColumn);
        columns.setFillHeight(true);
        HBox.setHgrow(leftColumn, Priority.ALWAYS);
        HBox.setHgrow(rightColumn, Priority.ALWAYS);
        leftColumn.prefWidthProperty().bind(columns.widthProperty().multiply(0.55));
        rightColumn.prefWidthProperty().bind(columns.widthProperty().multiply(0.45));
        leftColumn.setMaxWidth(Double.MAX_VALUE);
        rightColumn.setMaxWidth(Double.MAX_VALUE);
        leftColumn.setMaxHeight(Double.MAX_VALUE);
        rightColumn.setMaxHeight(Double.MAX_VALUE);

        getChildren().add(columns);
    }

    public void update(String datasetName, String fastestAlgorithmName, String insightText) {
        selectedDataset.setText("Selected Dataset: " + datasetName);
        fastestAlgorithm.setText("Fastest Algorithm: " + fastestAlgorithmName);
        insight.setText(insightText);
    }
}
