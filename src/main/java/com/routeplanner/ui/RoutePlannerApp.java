package com.routeplanner.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class RoutePlannerApp extends Application {

    @Override
    public void start(Stage stage) {
        RoutePlannerView view = new RoutePlannerView();

        Scene scene = new Scene(view.getRoot(), 1200, 760);
        scene.getStylesheets().add(getClass().getResource("/com/routeplanner/style.css").toExternalForm());

        stage.setTitle("Route Planner – Graph, Dijkstra, Sorting & Binary Search");
        stage.setScene(scene);
        stage.setMinWidth(1000);
        stage.setMinHeight(650);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
