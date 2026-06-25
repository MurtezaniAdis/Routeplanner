package com.routeplanner.model;

import java.util.Objects;

public class Place implements Comparable<Place> {

    private final String name;
    private final double x;
    private final double y;

    public Place(String name, double x, double y) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Place name must not be empty.");
        }
        this.name = name;
        this.x = x;
        this.y = y;
    }

    public String getName() {
        return name;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    @Override
    public int compareTo(Place other) {
        return this.name.compareToIgnoreCase(other.name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Place other)) return false;
        return name.equalsIgnoreCase(other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name.toLowerCase());
    }

    @Override
    public String toString() {
        return name;
    }
}
