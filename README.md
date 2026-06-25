# Route Planner – Java/JavaFX Project

A route planner for a fictional city map. Places (e.g. buildings)
are managed as nodes, roads/paths as weighted connections. The application
computes shortest routes, keeps the place list sorted, and supports fast
lookups.

## Concepts used

| Concept | File | Use in this project |
|---|---|---|
| **Graph (adjacency list)** | `datastructure/Graph.java` | Stores places and roads; the foundation for all algorithms |
| **Dijkstra's algorithm** | `algorithms/Dijkstra.java` | Computes the shortest route between two places |
| **Quicksort** | `algorithms/Sorter.java` | Sorts places alphabetically (prerequisite for binary search) and by distance |
| **Binary search** | `algorithms/BinarySearch.java` | Efficiently finds a place by name in the sorted list |


## Running the project

Requirements: **Java 17+** and **Maven**.

```bash
cd routeplanner
mvn javafx:run
```

**This project was developed as part of a Data Structures and Algorithms course and combines multiple classical algorithms in a complete desktop application.**


