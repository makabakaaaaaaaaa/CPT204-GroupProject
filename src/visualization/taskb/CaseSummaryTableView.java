package visualization.taskb;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

/**
 * Case summary table under the comparison chart.
 */
public class CaseSummaryTableView extends VBox {
    private final TableView<TaskBResultAdapter.CaseSummaryRow> table;

    public CaseSummaryTableView() {
        getStyleClass().addAll("card", "taskb-result-card");
        setSpacing(10);
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);

        Label title = new Label("Case Summary");
        title.getStyleClass().add("page-subtitle");
        title.setStyle("-fx-font-weight: 700;");

        table = new TableView<>();
        table.getStyleClass().add("taska-table");

        TableColumn<TaskBResultAdapter.CaseSummaryRow, String> caseCol = new TableColumn<>("Case");
        caseCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getCaseNumber()));
        caseCol.setPrefWidth(70);

        TableColumn<TaskBResultAdapter.CaseSummaryRow, Number> nodesCol = new TableColumn<>("Nodes");
        nodesCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getNodes()));
        nodesCol.setPrefWidth(90);

        TableColumn<TaskBResultAdapter.CaseSummaryRow, Number> costCol = new TableColumn<>("Total Cost");
        costCol.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getTotalCost()));
        costCol.setPrefWidth(120);

        TableColumn<TaskBResultAdapter.CaseSummaryRow, String> dijkstraCol = new TableColumn<>("Dijkstra Runtime");
        dijkstraCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getDijkstraRuntime()));
        dijkstraCol.setPrefWidth(150);

        TableColumn<TaskBResultAdapter.CaseSummaryRow, String> aStarCol = new TableColumn<>("A* Runtime");
        aStarCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getAStarRuntime()));
        aStarCol.setPrefWidth(120);

        TableColumn<TaskBResultAdapter.CaseSummaryRow, String> idaStarCol = new TableColumn<>("IDA* Runtime");
        idaStarCol.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().getIdaStarRuntime()));
        idaStarCol.setPrefWidth(120);

        table.getColumns().addAll(caseCol, nodesCol, costCol, dijkstraCol, aStarCol, idaStarCol);
        table.setPrefHeight(220);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        getChildren().addAll(title, table);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    public void update(TaskBResultAdapter adapter) {
        table.setItems(adapter.getSummaryRows());
    }
}
