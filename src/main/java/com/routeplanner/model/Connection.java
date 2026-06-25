package com.routeplanner.model;

public class Connection {

    private final Place target;
    private final double distance;

    public Connection(Place target, double distance) {
        if (distance < 0) {
            throw new IllegalArgumentException("Distance must not be negative.");
        }
        this.target = target;
        this.distance = distance;
    }

    public Place getTarget() {
        return target;
    }

    public double getDistance() {
        return distance;
    }

    @Override
    public String toString() {
        return "-> " + target.getName() + " (" + distance + " km)";
    }
}
