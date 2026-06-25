package com.routeplanner.algorithms;

import com.routeplanner.model.Place;

import java.util.Comparator;
import java.util.List;

public class Sorter {

    private Sorter() {
    }

    public static <T> void quicksort(List<T> list, Comparator<T> comparator) {
        if (list.size() < 2) {
            return;
        }
        quicksort(list, 0, list.size() - 1, comparator);
    }

    public static void sortAlphabetically(List<Place> places) {
        quicksort(places, Comparator.naturalOrder());
    }

    private static <T> void quicksort(List<T> list, int low, int high, Comparator<T> comparator) {
        if (low < high) {
            int pivotIndex = partition(list, low, high, comparator);
            quicksort(list, low, pivotIndex - 1, comparator);
            quicksort(list, pivotIndex + 1, high, comparator);
        }
    }

    private static <T> int partition(List<T> list, int low, int high, Comparator<T> comparator) {
        T pivot = list.get(high);
        int i = low - 1;

        for (int j = low; j < high; j++) {
            if (comparator.compare(list.get(j), pivot) <= 0) {
                i++;
                swap(list, i, j);
            }
        }
        swap(list, i + 1, high);
        return i + 1;
    }

    private static <T> void swap(List<T> list, int i, int j) {
        T temp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, temp);
    }
}
