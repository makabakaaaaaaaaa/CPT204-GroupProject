package sorting;

import java.util.List;

import model.CandidateLocation;

/**
 * Quick sort skeleton implementation for candidate locations.
 */
public class QuickSorter implements Sorter {
    @Override
    public List<CandidateLocation> sort(List<CandidateLocation> locations) {
        quickSort(locations, 0, locations.size() - 1);
        return locations;
    }

    private void quickSort(List<CandidateLocation> locations, int first, int last) {
        if (last > first) {
            int pivotIndex = partition(locations, first, last);
            quickSort(locations, first, pivotIndex - 1);
            quickSort(locations, pivotIndex + 1, last);
        }
    }

    /** Partition the array list[first...last] */
    private int partition(List<CandidateLocation> locations, int first, int last) {
        CandidateLocation pivot = locations.get(first); // Choose the first element as the pivot
        int low = first + 1; // Index for forward search
        int high = last; // Index for backward search

        while (high > low) {
            // Search forward from left
            while (low <= high && compareByRankingRule(locations.get(low), pivot) <= 0)
                low++;

            // Search backward from right
            while (low <= high && compareByRankingRule(locations.get(high), pivot) > 0)
                high--;

            // Swap two elements in the list
            if (high > low) {
                CandidateLocation temp = locations.get(high);
                locations.set(high, locations.get(low));
                locations.set(low, temp);
            }
        }

        while (high > first && compareByRankingRule(locations.get(high), pivot) >= 0)
            high--;

        // Swap pivot with list[high]
        if (compareByRankingRule(locations.get(high), pivot) <= 0) {
            locations.set(first, locations.get(high));
            locations.set(high, pivot);
            return high;
        }
        else {
            return first;
        }
    }
}
