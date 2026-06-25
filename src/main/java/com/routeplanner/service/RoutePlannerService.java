package com.routeplanner.service;

import com.routeplanner.algorithms.BinarySearch;
import com.routeplanner.algorithms.Dijkstra;
import com.routeplanner.algorithms.Sorter;
import com.routeplanner.datastructure.Graph;
import com.routeplanner.model.Place;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RoutePlannerService {

    private final Graph graph = new Graph();

    public void addPlace(String name, double x, double y) {
        graph.addPlace(new Place(name, x, y));
    }

    public void addConnection(String placeA, String placeB, double distance) {
        Place a = findPlaceOrThrow(placeA);
        Place b = findPlaceOrThrow(placeB);
        graph.addConnection(a, b, distance);
    }

    public boolean removePlace(String name) {
        Place place = findPlace(name);
        return place != null && graph.removePlace(place);
    }

    public Place findPlace(String name) {
        List<Place> sortedPlaces = getPlacesSortedAlphabetically();
        return BinarySearch.search(sortedPlaces, name);
    }

    private Place findPlaceOrThrow(String name) {
        Place place = findPlace(name);
        if (place == null) {
            throw new IllegalArgumentException("Place not found: " + name);
        }
        return place;
    }

    public List<Place> getPlacesSortedAlphabetically() {
        List<Place> places = new ArrayList<>(graph.getAllPlaces());
        Sorter.sortAlphabetically(places);
        return places;
    }

    public Dijkstra.Result computeShortestRoute(String startName, String targetName) {
        Place start = findPlaceOrThrow(startName);
        Place target = findPlaceOrThrow(targetName);
        return new Dijkstra(graph).shortestPath(start, target);
    }

    public List<PlaceWithDistance> getPlacesSortedByDistanceFrom(String originName) {
        Place origin = findPlaceOrThrow(originName);
        Dijkstra dijkstra = new Dijkstra(graph);

        List<PlaceWithDistance> result = new ArrayList<>();
        for (Place place : graph.getAllPlaces()) {
            if (place.equals(origin)) {
                continue;
            }
            Dijkstra.Result path = dijkstra.shortestPath(origin, place);
            result.add(new PlaceWithDistance(place, path.totalDistance()));
        }

        Sorter.quicksort(result, Comparator.comparingDouble(PlaceWithDistance::distance));
        return result;
    }

    public Graph getGraph() {
        return graph;
    }

    public record PlaceWithDistance(Place place, double distance) {
    }
}
