package com.routeplanner.algorithms;

import com.routeplanner.model.Place;

import java.util.List;

public class BinarySearch {

    private BinarySearch() {
    }

    public static Place search(List<Place> sortedPlaces, String searchName) {
        int low = 0;
        int high = sortedPlaces.size() - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            Place placeAtMid = sortedPlaces.get(mid);
            int comparison = placeAtMid.getName().compareToIgnoreCase(searchName);

            if (comparison == 0) {
                return placeAtMid;
            } else if (comparison < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return null;
    }
}
