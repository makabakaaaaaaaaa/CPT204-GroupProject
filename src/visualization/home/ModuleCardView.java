package visualization.home;

import java.util.List;

import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import visualization.common.AnimationUtils;

/**
 * Reusable module overview card for the Home page.
 */
public class ModuleCardView extends VBox {
    public ModuleCardView(String titleText,
            String descriptionText,
            List<String> checklist,
            String statusText,
            boolean completed,
            String buttonText,
            Runnable onOpen) {
        setSpacing(10);
        setPadding(new Insets(20));
        getStyleClass().addAll("card", "module-card", "home-module-card", "card-hover");

        Label title = new Label(titleText);
        title.getStyleClass().addAll("page-subtitle", "card-title");

        Label description = new Label(descriptionText);
        description.getStyleClass().add("module-description-label");
        description.setWrapText(true);
        description.setMaxWidth(Double.MAX_VALUE);

        Label status = new Label(statusText);
        status.getStyleClass().add(completed ? "status-completed" : "status-progress");

        VBox checks = new VBox(8);
        for (String item : checklist) {
            Label checkLabel = new Label("- " + item);
            checkLabel.setWrapText(true);
            checkLabel.setMaxWidth(Double.MAX_VALUE);
            if (item.startsWith("Latest:") || item.startsWith("Placeholder:")) {
                checkLabel.getStyleClass().add("module-evidence-label");
            }
            checks.getChildren().add(checkLabel);
        }
        checks.setMaxWidth(Double.MAX_VALUE);

        Button openButton = new Button(buttonText);
        openButton.getStyleClass().add("primary-button");
        openButton.setOnAction(event -> onOpen.run());
        openButton.setMinWidth(120);
        openButton.setPrefWidth(Region.USE_COMPUTED_SIZE);

        VBox leftContent = new VBox(10);
        leftContent.getChildren().addAll(title, description, status, checks);
        leftContent.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(leftContent, Priority.ALWAYS);

        VBox rightAction = new VBox();
        rightAction.setAlignment(Pos.BOTTOM_RIGHT);
        rightAction.setFillWidth(false);
        rightAction.setPadding(new Insets(0, 6, 10, 0));
        rightAction.setMinWidth(96);
        Region actionSpacer = new Region();
        VBox.setVgrow(actionSpacer, Priority.ALWAYS);
        rightAction.getChildren().addAll(actionSpacer, openButton);

        HBox contentRow = new HBox(8);
        contentRow.setAlignment(Pos.TOP_LEFT);
        contentRow.getChildren().addAll(leftContent, rightAction);
        HBox.setHgrow(contentRow, Priority.ALWAYS);
        VBox.setVgrow(contentRow, Priority.ALWAYS);

        getChildren().add(contentRow);

        AnimationUtils.scaleOnHover(this);
    }
}
