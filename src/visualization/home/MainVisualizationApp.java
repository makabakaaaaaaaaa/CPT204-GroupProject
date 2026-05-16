package visualization.home;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import visualization.common.VisualizationConfig;

/**
 * Standalone JavaFX launcher for the visualization layer.
 */
public class MainVisualizationApp extends Application {
    @Override
    public void start(Stage stage) {
        HomeDashboardView root = new HomeDashboardView();
        Scene scene = new Scene(root, VisualizationConfig.WINDOW_WIDTH, VisualizationConfig.WINDOW_HEIGHT);
        scene.getStylesheets().add(getClass().getResource(VisualizationConfig.CSS_PATH).toExternalForm());

        stage.setTitle(VisualizationConfig.APP_TITLE);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
