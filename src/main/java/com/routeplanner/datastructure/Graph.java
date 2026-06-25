package com.routeplanner.datastructure;

import com.routeplanner.model.Place;
import com.routeplanner.model.Connection;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Graph {

    private final Map<Place, List<Connection>> adjacencyList = new LinkedHashMap<>();

    public void addPlace(Place place) {
        adjacencyList.putIfAbsent(place, new ArrayList<>());
    }

    public void addConnection(Place a, Place b, double distance) {
        if (!adjacencyList.containsKey(a) || !adjacencyList.containsKey(b)) {
            throw new IllegalArgumentException("Both places must be added with addPlace() first.");
        }
        if (a.equals(b)) {
            throw new IllegalArgumentException("Start and target place must not be identical.");
        }
        adjacencyList.get(a).add(new Connection(b, distance));
        adjacencyList.get(b).add(new Connection(a, distance));
    }

    public List<Connection> getConnections(Place place) {
        return adjacencyList.getOrDefault(place, List.of());
    }

    public List<Place> getAllPlaces() {
        return new ArrayList<>(adjacencyList.keySet());
    }

    public boolean containsPlace(Place place) {
        return adjacencyList.containsKey(place);
    }

    public int placeCount() {
        return adjacencyList.size();
    }

    public int connectionCount() {
        return adjacencyList.values().stream().mapToInt(List::size).sum() / 2;
    }

    public boolean removePlace(Place place) {
        if (!adjacencyList.containsKey(place)) {
            return false;
        }
        adjacencyList.remove(place);
        for (List<Connection> edges : adjacencyList.values()) {
            edges.removeIf(c -> c.getTarget().equals(place));
        }
        return true;
    }
}
