package com.routeplanner.ui;

import com.routeplanner.datastructure.Graph;
import com.routeplanner.model.Place;
import com.routeplanner.model.Connection;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;
import java.util.Set;

public class GraphCanvas {

    private static final double NODE_RADIUS = 18;

    private final Canvas canvas;
    private Graph graph;
    private List<Place> highlightedPath = List.of();
    private Place selectedStart;
    private Place selectedTarget;

    public GraphCanvas(double width, double height) {
        this.canvas = new Canvas(width, height);
    }

    public Canvas getCanvas() {
        return canvas;
    }

    public void setGraph(Graph graph) {
        this.graph = graph;
        draw();
    }

    public void setHighlightedPath(List<Place> path) {
        this.highlightedPath = path == null ? List.of() : path;
        draw();
    }

    public void setSelection(Place start, Place target) {
        this.selectedStart = start;
        this.selectedTarget = target;
        draw();
    }

    public Place placeAtPosition(double x, double y) {
        if (graph == null) return null;
        for (Place place : graph.getAllPlaces()) {
            double dx = place.getX() - x;
            double dy = place.getY() - y;
            if (Math.sqrt(dx * dx + dy * dy) <= NODE_RADIUS) {
                return place;
            }
        }
        return null;
    }

    public void draw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.setFill(Color.web("#F7F5F0"));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        if (graph == null) {
            return;
        }

        Set<Place> pathNodes = Set.copyOf(highlightedPath);

        // 1. Draw all edges (in the background)
        for (Place place : graph.getAllPlaces()) {
            for (Connection edge : graph.getConnections(place)) {
                Place neighbor = edge.getTarget();
                boolean onPath = isEdgeOnPath(place, neighbor);
                drawEdge(gc, place, neighbor, edge.getDistance(), onPath);
            }
        }

        // 2. Draw all nodes (in the foreground)
        for (Place place : graph.getAllPlaces()) {
            boolean onPath = pathNodes.contains(place);
            boolean isStart = place.equals(selectedStart);
            boolean isTarget = place.equals(selectedTarget);
            drawNode(gc, place, onPath, isStart, isTarget);
        }
    }

    private boolean isEdgeOnPath(Place a, Place b) {
        if (highlightedPath.size() < 2) return false;
        for (int i = 0; i < highlightedPath.size() - 1; i++) {
            Place p1 = highlightedPath.get(i);
            Place p2 = highlightedPath.get(i + 1);
            if ((p1.equals(a) && p2.equals(b)) || (p1.equals(b) && p2.equals(a))) {
                return true;
            }
        }
        return false;
    }

    private void drawEdge(GraphicsContext gc, Place a, Place b, double distance, boolean onPath) {
        gc.setStroke(onPath ? Color.web("#D96C3F") : Color.web("#C9C2B4"));
        gc.setLineWidth(onPath ? 4 : 1.8);
        gc.strokeLine(a.getX(), a.getY(), b.getX(), b.getY());

        // Distance label at the midpoint of the edge
        double mx = (a.getX() + b.getX()) / 2;
        double my = (a.getY() + b.getY()) / 2;
        gc.setFill(onPath ? Color.web("#D96C3F") : Color.web("#8A8472"));
        gc.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 11));
        gc.fillText(formatDistance(distance), mx + 4, my - 4);
    }

    private void drawNode(GraphicsContext gc, Place place, boolean onPath, boolean isStart, boolean isTarget) {
        Color fillColor;
        if (isStart) {
            fillColor = Color.web("#3F7D58");
        } else if (isTarget) {
            fillColor = Color.web("#A33B3B");
        } else if (onPath) {
            fillColor = Color.web("#D96C3F");
        } else {
            fillColor = Color.web("#2E2A24");
        }

        gc.setFill(fillColor);
        gc.fillOval(place.getX() - NODE_RADIUS, place.getY() - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);

        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2);
        gc.strokeOval(place.getX() - NODE_RADIUS, place.getY() - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);

        gc.setFill(Color.web("#2E2A24"));
        gc.setFont(Font.font("Segoe UI", FontWeight.SEMI_BOLD, 13));
        gc.fillText(place.getName(), place.getX() - NODE_RADIUS, place.getY() + NODE_RADIUS + 16);
    }

    private String formatDistance(double distance) {
        if (distance == Math.floor(distance)) {
            return String.format("%.0f km", distance);
        }
        return String.format("%.1f km", distance);
    }
}
