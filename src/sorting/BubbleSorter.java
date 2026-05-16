package sorting;

import java.util.List;
import model.CandidateLocation;

/**
 * Optimized Bubble Sort implementation for candidate locations.
 */
public class BubbleSorter implements Sorter {
    @Override
    public List<CandidateLocation> sort(List<CandidateLocation> locations) {
        int n = locations.size();
        boolean swapped = true;

        while (swapped) {
            swapped = false;
            int lastSwapIndex = 0;

            for (int i = 1; i < n; i++) {
                if (compareByRankingRule(locations.get(i - 1), locations.get(i)) > 0) {
                    swap(locations, i - 1, i);
                    swapped = true;
                    lastSwapIndex = i;
                }
            }

            // Elements after lastSwapIndex are already in correct order
            n = lastSwapIndex;
        }

        return locations;
    }

    private void swap(List<CandidateLocation> locations, int i, int j) {
        CandidateLocation temp = locations.get(i);
        locations.set(i, locations.get(j));
        locations.set(j, temp);
    }
}

