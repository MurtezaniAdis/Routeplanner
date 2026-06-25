package com.routeplanner.ui;

import com.routeplanner.algorithms.Dijkstra;
import com.routeplanner.model.Place;
import com.routeplanner.service.RoutePlannerService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;
import java.util.Locale;

public class RoutePlannerView {

    private final RoutePlannerService service = new RoutePlannerService();
    private final GraphCanvas graphCanvas = new GraphCanvas(760, 640);

    private final ComboBox<String> startSelector = new ComboBox<>();
    private final ComboBox<String> targetSelector = new ComboBox<>();
    private final Label resultLabel = new Label();
    private final Label mapHint = new Label();
    private final ListArea placeList;
    private final TextArea logArea = new TextArea();

    private boolean placementModeActive = false;
    private String pendingPlaceName = null;

    private final BorderPane root = new BorderPane();

    public RoutePlannerView() {
        this.placeList = new ListArea();
        loadSampleData();
        root.setTop(buildHeader());
        root.setLeft(buildLeftPanel());
        root.setCenter(buildGraphArea());
        root.setBottom(buildLogArea());
        refreshAll();
    }

    public Parent getRoot() {
        return root;
    }

    private Node buildHeader() {
        Label title = new Label("Route Planner");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));

        Label subtitle = new Label("Graph  ·  Dijkstra  ·  Quicksort  ·  Binary Search");
        subtitle.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 13));
        subtitle.setStyle("-fx-text-fill: #8A8472;");

        VBox box = new VBox(2, title, subtitle);
        box.setPadding(new Insets(18, 24, 12, 24));
        box.setStyle("-fx-background-color: #F1EEE6; -fx-border-color: #D8D2C2; -fx-border-width: 0 0 1 0;");
        return box;
    }

    private Node buildLeftPanel() {
        VBox box = new VBox(18);
        box.setPadding(new Insets(20));
        box.setPrefWidth(380);
        box.setStyle("-fx-background-color: #FBFAF7; -fx-border-color: #D8D2C2; -fx-border-width: 0 1 0 0;");

        box.getChildren().add(buildPlaceManagementSection());
        box.getChildren().add(buildPlaceListSection());
        box.getChildren().add(buildConnectionSection());
        box.getChildren().add(buildRouteSection());
        box.getChildren().add(buildSortSection());

        ScrollPane scroll = new ScrollPane(box);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent;");
        return scroll;
    }

    private TitledPane section(String title, Node content) {
        TitledPane pane = new TitledPane(title, content);
        pane.setCollapsible(false);
        pane.setStyle("-fx-font-weight: bold;");
        return pane;
    }

    private Node buildPlaceManagementSection() {
        TextField nameField = new TextField();
        nameField.setPromptText("Place name, e.g. Library");

        Button addButton = new Button("Add place (choose position on map)");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setWrapText(true);
        addButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                log("Please enter a place name.");
                return;
            }
            if (service.findPlace(name) != null) {
                log("Error: place '" + name + "' already exists.");
                return;
            }
            startPlacementMode(name);
            nameField.clear();
        });

        Button removeButton = new Button("Remove place");
        removeButton.setMaxWidth(Double.MAX_VALUE);
        removeButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (service.removePlace(name)) {
                log("Place removed: " + name);
                nameField.clear();
                refreshAll();
            } else {
                log("Place not found: " + name);
            }
        });

        VBox box = new VBox(8, nameField, addButton, removeButton);
        return section("1. Manage places", box);
    }

    private Node buildPlaceListSection() {
        VBox box = new VBox(6, placeList.listView);
        return section("All places (alphabetical, quicksort)", box);
    }

    private Node buildConnectionSection() {
        TextField fromField = new TextField();
        fromField.setPromptText("From (place name)");
        TextField toField = new TextField();
        toField.setPromptText("To (place name)");
        TextField distanceField = new TextField();
        distanceField.setPromptText("Distance in km, e.g. 3.5");

        Button button = new Button("Add connection");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> {
            try {
                double distance = Double.parseDouble(distanceField.getText().trim().replace(",", "."));
                service.addConnection(fromField.getText().trim(), toField.getText().trim(), distance);
                log(String.format(Locale.US, "Connection added: %s <-> %s (%.1f km)",
                        fromField.getText().trim(), toField.getText().trim(), distance));
                fromField.clear();
                toField.clear();
                distanceField.clear();
                refreshAll();
            } catch (NumberFormatException ex) {
                log("Error: distance must be a number.");
            } catch (IllegalArgumentException ex) {
                log("Error: " + ex.getMessage());
            }
        });

        VBox box = new VBox(8, fromField, toField, distanceField, button);
        return section("2. Add connections (roads)", box);
    }

    private Node buildRouteSection() {
        startSelector.setPromptText("Choose start place");
        targetSelector.setPromptText("Choose target place");
        startSelector.setMaxWidth(Double.MAX_VALUE);
        targetSelector.setMaxWidth(Double.MAX_VALUE);

        Button computeButton = new Button("Compute shortest route (Dijkstra)");
        computeButton.setMaxWidth(Double.MAX_VALUE);
        computeButton.setOnAction(e -> computeRoute());

        resultLabel.setWrapText(true);
        resultLabel.setStyle("-fx-font-size: 13px;");

        VBox box = new VBox(8, startSelector, targetSelector, computeButton, resultLabel);
        return section("3. Compute route", box);
    }

    private Node buildSortSection() {
        ComboBox<String> originSelector = new ComboBox<>();
        originSelector.setPromptText("Choose origin place");
        originSelector.setMaxWidth(Double.MAX_VALUE);
        originSelector.itemsProperty().bind(startSelector.itemsProperty());

        Button button = new Button("Sort places by distance");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> {
            String origin = originSelector.getValue();
            if (origin == null) {
                log("Please choose an origin place first.");
                return;
            }
            try {
                List<RoutePlannerService.PlaceWithDistance> sorted = service.getPlacesSortedByDistanceFrom(origin);
                StringBuilder sb = new StringBuilder("Distances from " + origin + " (sorted):\n");
                for (RoutePlannerService.PlaceWithDistance item : sorted) {
                    String distanceText = Double.isInfinite(item.distance())
                            ? "unreachable"
                            : String.format(Locale.US, "%.1f km", item.distance());
                    sb.append("  • ").append(item.place().getName()).append(": ").append(distanceText).append("\n");
                }
                log(sb.toString());
            } catch (IllegalArgumentException ex) {
                log("Error: " + ex.getMessage());
            }
        });

        VBox box = new VBox(8, originSelector, button);
        return section("4. Places sorted by distance", box);
    }

    private Node buildGraphArea() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(20));
        box.setAlignment(Pos.TOP_CENTER);

        mapHint.setStyle("-fx-text-fill: #8A8472; -fx-font-size: 12px;");
        setDefaultHint();

        graphCanvas.getCanvas().setOnMouseClicked(e -> {
            if (placementModeActive) {
                placePendingPlace(e.getX(), e.getY());
                return;
            }
            Place clicked = graphCanvas.placeAtPosition(e.getX(), e.getY());
            if (clicked == null) return;
            if (startSelector.getValue() == null || targetSelector.getValue() != null) {
                startSelector.setValue(clicked.getName());
                targetSelector.setValue(null);
                graphCanvas.setHighlightedPath(List.of());
            } else {
                targetSelector.setValue(clicked.getName());
            }
        });

        StackPane canvasWrapper = new StackPane(graphCanvas.getCanvas());
        canvasWrapper.setStyle("-fx-border-color: #D8D2C2; -fx-border-width: 1;");

        box.getChildren().addAll(mapHint, canvasWrapper);
        return box;
    }

    private Node buildLogArea() {
        logArea.setEditable(false);
        logArea.setPrefHeight(120);
        logArea.setWrapText(true);
        logArea.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 12px;");

        VBox box = new VBox(4, new Label("Log"), logArea);
        box.setPadding(new Insets(10, 20, 16, 20));
        return box;
    }

    private void startPlacementMode(String name) {
        placementModeActive = true;
        pendingPlaceName = name;
        mapHint.setText("Click on the map to place \"" + name + "\" there …");
        mapHint.setStyle("-fx-text-fill: #D96C3F; -fx-font-weight: bold; -fx-font-size: 12px;");
    }

    private void placePendingPlace(double x, double y) {
        try {
            service.addPlace(pendingPlaceName, x, y);
            log(String.format(Locale.US, "Place added: %s (position %.0f, %.0f)", pendingPlaceName, x, y));
        } catch (IllegalArgumentException ex) {
            log("Error: " + ex.getMessage());
        } finally {
            placementModeActive = false;
            pendingPlaceName = null;
            setDefaultHint();
            refreshAll();
        }
    }

    private void setDefaultHint() {
        mapHint.setText("Click two places to choose start and target directly on the map.");
        mapHint.setStyle("-fx-text-fill: #8A8472; -fx-font-size: 12px;");
    }

    private void computeRoute() {
        String start = startSelector.getValue();
        String target = targetSelector.getValue();
        if (start == null || target == null) {
            resultLabel.setText("Please select a start and target place.");
            return;
        }
        try {
            Dijkstra.Result result = service.computeShortestRoute(start, target);
            if (!result.pathExists()) {
                resultLabel.setText("No path exists between " + start + " and " + target + ".");
                graphCanvas.setHighlightedPath(List.of());
                log("No route found: " + start + " -> " + target);
                return;
            }
            String pathText = result.path().stream().map(Place::getName).reduce((a, b) -> a + " → " + b).orElse("");
            resultLabel.setText(String.format(Locale.US,
                    "Shortest route (%.1f km):\n%s", result.totalDistance(), pathText));
            graphCanvas.setHighlightedPath(result.path());
            graphCanvas.setSelection(result.path().get(0), result.path().get(result.path().size() - 1));
            log(String.format(Locale.US, "Route computed: %s (%.1f km total)", pathText, result.totalDistance()));
        } catch (IllegalArgumentException ex) {
            resultLabel.setText("Error: " + ex.getMessage());
        }
    }

    private void refreshAll() {
        List<String> names = service.getPlacesSortedAlphabetically().stream().map(Place::getName).toList();
        String currentStart = startSelector.getValue();
        String currentTarget = targetSelector.getValue();

        startSelector.getItems().setAll(names);
        targetSelector.getItems().setAll(names);

        if (names.contains(currentStart)) startSelector.setValue(currentStart);
        if (names.contains(currentTarget)) targetSelector.setValue(currentTarget);

        graphCanvas.setGraph(service.getGraph());
        placeList.refresh(names);
    }

    private void log(String text) {
        logArea.appendText(text + "\n");
    }

    private void loadSampleData() {
        service.addPlace("Central Station", 100, 350);
        service.addPlace("Library", 280, 180);
        service.addPlace("Cafeteria", 280, 520);
        service.addPlace("Lecture Hall", 460, 350);
        service.addPlace("Sports Field", 640, 180);
        service.addPlace("Dormitory", 640, 520);
        service.addPlace("North Library", 460, 80);

        service.addConnection("Central Station", "Library", 2.5);
        service.addConnection("Central Station", "Cafeteria", 3.0);
        service.addConnection("Library", "Lecture Hall", 1.8);
        service.addConnection("Cafeteria", "Lecture Hall", 2.2);
        service.addConnection("Lecture Hall", "Sports Field", 2.0);
        service.addConnection("Lecture Hall", "Dormitory", 2.6);
        service.addConnection("Sports Field", "Dormitory", 3.4);
        service.addConnection("Library", "North Library", 1.2);
        service.addConnection("North Library", "Sports Field", 2.9);

        log("Sample data loaded (7 places, 9 connections).");
    }

    private static class ListArea {
        final ListView<String> listView = new ListView<>();

        ListArea() {
            listView.setPrefHeight(140);
        }

        void refresh(List<String> names) {
            listView.getItems().setAll(names);
        }
    }
}
