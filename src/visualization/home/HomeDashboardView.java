package visualization.home;

import java.util.List;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import visualization.common.AnimationUtils;
import visualization.common.VisualizationConfig;
import visualization.taska.TaskADashboardView;
import visualization.taska.TaskAResultAdapter;

/**
 * Home dashboard with sidebar navigation and module cards.
 */
public class HomeDashboardView extends BorderPane {
    private final Button homeButton;
    private final Button taskAButton;
    private final Button taskBButton;
    private final Button aboutButton;

    private final StackPane mainContentHost;
    private final TaskAResultAdapter taskAResultAdapter;

    public HomeDashboardView() {
        taskAResultAdapter = new TaskAResultAdapter();
        homeButton = createSidebarButton("Home");
        taskAButton = createSidebarButton("Task A Sorting");
        taskBButton = createSidebarButton("Task B Paths");
        aboutButton = createSidebarButton("About");

        VBox sidebar = buildSidebar();
        mainContentHost = new StackPane();
        mainContentHost.getStyleClass().addAll("root-dark", "home-page", "home-page-content");

        setLeft(sidebar);
        setCenter(mainContentHost);

        homeButton.setOnAction(event -> showHomePage());
        taskAButton.setOnAction(event -> openTaskA());
        taskBButton.setOnAction(event -> showTaskBPlaceholder());
        aboutButton.setOnAction(event -> showAboutPlaceholder());

        showHomePage();
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(8);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(VisualizationConfig.SIDEBAR_WIDTH);
        sidebar.setPadding(new Insets(20));

        Label brand = new Label("UIIS");
        brand.getStyleClass().add("page-title");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidebar.getChildren().addAll(brand, homeButton, taskAButton, taskBButton, aboutButton, spacer);
        return sidebar;
    }

    private Button createSidebarButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("sidebar-item");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private void setSelectedNav(Button selected) {
        for (Button button : List.of(homeButton, taskAButton, taskBButton, aboutButton)) {
            button.getStyleClass().remove("sidebar-item-selected");
        }
        selected.getStyleClass().add("sidebar-item-selected");
    }

    private void showHomePage() {
        setSelectedNav(homeButton);

        VBox homeContent = new VBox(24);
        homeContent.getStyleClass().addAll("home-content", "home-content-wrapper");
        homeContent.setMaxWidth(1230);
        Label title = new Label("Urban Infrastructure Inspection System");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label("Sorting Evaluation and Shortest Path Analysis");
        subtitle.getStyleClass().add("page-subtitle");

        VBox headerBox = new VBox(8, title, subtitle);
        headerBox.getStyleClass().add("home-header");

        VBox workflowCard = buildWorkflowCard();
        workflowCard.setMaxWidth(Double.MAX_VALUE);
        HBox moduleCards = buildModuleCards();
        moduleCards.setMaxWidth(Double.MAX_VALUE);
        HBox summaryRow = buildBottomSummaryRow();
        summaryRow.setMaxWidth(Double.MAX_VALUE);

        homeContent.getChildren().addAll(headerBox, workflowCard, moduleCards, summaryRow);
        StackPane wrapper = new StackPane(homeContent);
        StackPane.setAlignment(homeContent, Pos.TOP_LEFT);
        wrapper.setAlignment(Pos.TOP_LEFT);
        mainContentHost.getChildren().setAll(wrapper);
        AnimationUtils.fadeIn(homeContent);
    }

    private VBox buildWorkflowCard() {
        VBox card = new VBox(10);
        card.getStyleClass().addAll("card", "workflow-card", "home-workflow-card");

        Label title = new Label("System Workflow");
        title.getStyleClass().addAll("page-subtitle", "card-title");
        Label note = new Label("Task A generates selected_targets.csv for Task B path computation.");
        note.getStyleClass().add("home-workflow-note");

        HBox row = new HBox(22);
        row.getStyleClass().addAll("workflow-row", "home-workflow-row");
        WorkflowStepView step1 = new WorkflowStepView("Candidate CSV Files");
        Label arrow1 = new Label("->");
        WorkflowStepView step2 = new WorkflowStepView("Task A Sorting");
        Label arrow2 = new Label("->");
        WorkflowStepView step3 = new WorkflowStepView("selected_targets.csv");
        Label arrow3 = new Label("->");
        WorkflowStepView step4 = new WorkflowStepView("Task B Path Computation");

        row.getChildren().addAll(step1, arrow1, step2, arrow2, step3, arrow3, step4);

        List<Node> sequence = List.of(step1, arrow1, step2, arrow2, step3, arrow3, step4);
        for (int i = 0; i < sequence.size(); i++) {
            Node node = sequence.get(i);
            node.setOpacity(0);
            PauseTransition delay = new PauseTransition(Duration.millis(120L * i));
            delay.setOnFinished(event -> AnimationUtils.fadeIn(node));
            delay.play();
        }

        card.getChildren().addAll(title, note, row);
        return card;
    }

    private HBox buildModuleCards() {
        HBox row = new HBox(22);
        row.getStyleClass().addAll("home-module-row", "home-section-row");

        ModuleCardView taskACard = new ModuleCardView(
                "Task A - Sorting Evaluation",
                "Compare Bubble Sort, Quick Sort, and Merge Sort.",
                List.of("Latest: 30 selected targets, consistency passed.", "Runtime comparison", "Top 10 selected locations", "Consistency check"),
                "Completed",
                true,
                "Open Task A",
                this::openTaskA
        );

        ModuleCardView taskBCard = new ModuleCardView(
                "Task B - Shortest Path Analysis",
                "Compute shortest paths for selected inspection targets.",
                List.of("Placeholder: path visualization will be added by the Task B developer.", "Graph construction", "Dijkstra algorithm", "Path result table"),
                "Completed",
                true,
                "Open Task B",
                this::showTaskBPlaceholder
        );

        HBox.setHgrow(taskACard, Priority.ALWAYS);
        HBox.setHgrow(taskBCard, Priority.ALWAYS);
        taskACard.setMaxWidth(Double.MAX_VALUE);
        taskBCard.setMaxWidth(Double.MAX_VALUE);
        taskACard.prefWidthProperty().bind(row.widthProperty().subtract(row.spacingProperty()).divide(2));
        taskBCard.prefWidthProperty().bind(row.widthProperty().subtract(row.spacingProperty()).divide(2));
        row.getChildren().addAll(taskACard, taskBCard);
        return row;
    }

    private HBox buildBottomSummaryRow() {
        HBox row = new HBox(20);
        row.getStyleClass().addAll("home-summary-row", "home-section-row");
        row.getChildren().addAll(
                summaryCard("Data Integrity", "CSV inputs, selected targets, and consistency checks are saved as evidence.", "home-summary-accent-blue"),
                summaryCard("Modular Design", "Task A and Task B are separated through selected_targets.csv.", "home-summary-accent-green"),
                summaryCard("Future Extension", "JavaFX views can later include Task B path visualization.", "home-summary-accent-purple")
        );
        return row;
    }

    private VBox summaryCard(String titleText, String descriptionText, String accentClass) {
        VBox card = new VBox(8);
        card.getStyleClass().addAll("card", "summary-card", "home-summary-card");
        card.getStyleClass().add(accentClass);

        Label title = new Label(titleText);
        title.getStyleClass().addAll("page-subtitle", "card-title");

        Label description = new Label(descriptionText);
        description.setWrapText(true);

        card.getChildren().addAll(title, description);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private void openTaskA() {
        setSelectedNav(taskAButton);
        TaskADashboardView taskAView = new TaskADashboardView(this::showHomePage, taskAResultAdapter);
        mainContentHost.getChildren().setAll(taskAView);
        AnimationUtils.fadeIn(taskAView);
    }

    private void showTaskBPlaceholder() {
        setSelectedNav(taskBButton);

        VBox card = new VBox(10);
        card.getStyleClass().add("card");

        Label title = new Label("Task B - Shortest Path Analysis");
        title.getStyleClass().add("page-title");

        Label text = new Label("Task B visualization will be implemented by the Task B developer.");
        text.getStyleClass().add("page-subtitle");

        card.getChildren().addAll(title, text);
        mainContentHost.getChildren().setAll(card);
        AnimationUtils.fadeIn(card);
    }

    private void showAboutPlaceholder() {
        setSelectedNav(aboutButton);

        VBox card = new VBox(10);
        card.getStyleClass().add("card");

        Label title = new Label("About");
        title.getStyleClass().add("page-title");

        Label text = new Label("Visualization layer for Task A sorting evaluation and future Task B integration.");
        text.getStyleClass().add("page-subtitle");

        card.getChildren().addAll(title, text);
        mainContentHost.getChildren().setAll(card);
        AnimationUtils.fadeIn(card);
    }
}
