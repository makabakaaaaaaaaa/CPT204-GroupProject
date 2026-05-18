package visualization.taska;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Top 10 selected locations table.
 */
public class TopTargetsTableView extends VBox {
    private final TableView<RowModel> table;

    public TopTargetsTableView() {
        setSpacing(10);
        getStyleClass().addAll("card", "table-card");
        setMaxHeight(Region.USE_PREF_SIZE);

        Label title = new Label("Top 10 Selected Locations");
        title.getStyleClass().addAll("summary-title", "card-title");

        table = new TableView<>();
        table.getStyleClass().add("taska-table");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(146);
        table.setMaxHeight(146);

        TableColumn<RowModel, Number> rank = new TableColumn<>("Rank");
        rank.setCellValueFactory(cell -> cell.getValue().rankProperty());

        TableColumn<RowModel, String> locationId = new TableColumn<>("Location ID");
        locationId.setCellValueFactory(cell -> cell.getValue().locationIdProperty());

        TableColumn<RowModel, Number> score = new TableColumn<>("Priority Score");
        score.setCellValueFactory(cell -> cell.getValue().priorityScoreProperty());

        table.getColumns().addAll(rank, locationId, score);
        getChildren().addAll(title, table);
    }

    public void updateRows(ObservableList<TaskAResultAdapter.TargetRow> rows) {
        ObservableList<RowModel> tableRows = FXCollections.observableArrayList();
        for (TaskAResultAdapter.TargetRow row : rows) {
            tableRows.add(new RowModel(row.getRank(), row.getLocationId(), row.getPriorityScore()));
        }
        table.setItems(tableRows);
    }

    public static class RowModel {
        private final SimpleIntegerProperty rank;
        private final SimpleStringProperty locationId;
        private final SimpleDoubleProperty priorityScore;

        public RowModel(int rank, String locationId, double priorityScore) {
            this.rank = new SimpleIntegerProperty(rank);
            this.locationId = new SimpleStringProperty(locationId);
            this.priorityScore = new SimpleDoubleProperty(priorityScore);
        }

        public SimpleIntegerProperty rankProperty() {
            return rank;
        }

        public SimpleStringProperty locationIdProperty() {
            return locationId;
        }

        public SimpleDoubleProperty priorityScoreProperty() {
            return priorityScore;
        }
    }
}
