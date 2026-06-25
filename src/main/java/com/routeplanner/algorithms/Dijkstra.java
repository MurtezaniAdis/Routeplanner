package com.routeplanner.algorithms;

import com.routeplanner.datastructure.Graph;
import com.routeplanner.model.Place;
import com.routeplanner.model.Connection;

import java.util.*;

public class Dijkstra {
    public record Result(List<Place> path, double totalDistance) {
        public boolean pathExists() {
            return !path.isEmpty();
        }
    }

    private final Graph graph;

    public Dijkstra(Graph graph) {
        this.graph = graph;
    }

    public Result shortestPath(Place start, Place target) {
        if (!graph.containsPlace(start) || !graph.containsPlace(target)) {
            throw new IllegalArgumentException("Start or target place is not present in the graph.");
        }

        Map<Place, Double> distance = new HashMap<>();
        Map<Place, Place> predecessor = new HashMap<>();
        Set<Place> visited = new HashSet<>();

        for (Place place : graph.getAllPlaces()) {
            distance.put(place, Double.POSITIVE_INFINITY);
        }
        distance.put(start, 0.0);

        PriorityQueue<Place> queue = new PriorityQueue<>(
                Comparator.comparingDouble(distance::get)
        );
        queue.add(start);

        while (!queue.isEmpty()) {
            Place current = queue.poll();

            if (visited.contains(current)) {
                continue;
            }
            visited.add(current);

            if (current.equals(target)) {
                break;
            }

            for (Connection edge : graph.getConnections(current)) {
                Place neighbor = edge.getTarget();
                if (visited.contains(neighbor)) {
                    continue;
                }
                double newDistance = distance.get(current) + edge.getDistance();
                if (newDistance < distance.get(neighbor)) {
                    distance.put(neighbor, newDistance);
                    predecessor.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }

        if (distance.get(target) == Double.POSITIVE_INFINITY) {
            return new Result(List.of(), Double.POSITIVE_INFINITY);
        }

        return new Result(reconstructPath(predecessor, start, target), distance.get(target));
    }

    private List<Place> reconstructPath(
            Map<Place, Place> predecessor,
            Place start,
            Place target) {

        LinkedList<Place> path = new LinkedList<>();

        Place current = target;
        path.addFirst(current);

        while (!current.equals(start)) {
            current = predecessor.get(current);
            path.addFirst(current);
        }

        return path;
    }
}
