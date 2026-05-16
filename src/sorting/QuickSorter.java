package sorting;

import java.util.List;

import model.CandidateLocation;

/**
 * Optimized Quick Sort implementation for candidate locations.
 */
public class QuickSorter implements Sorter {
    private static final int INSERTION_SORT_THRESHOLD = 10;

    @Override
    public List<CandidateLocation> sort(List<CandidateLocation> locations) {
        quickSort(locations, 0, locations.size() - 1);
        return locations;
    }

    private void quickSort(List<CandidateLocation> locations, int first, int last) {
        while (first < last) {
            if (last - first + 1 <= INSERTION_SORT_THRESHOLD) {
                insertionSort(locations, first, last);
                return;
            }

            int pivotIndex = partition(locations, first, last);

            if (pivotIndex - first < last - pivotIndex) {
                quickSort(locations, first, pivotIndex - 1);
                first = pivotIndex + 1;
            } else {
                quickSort(locations, pivotIndex + 1, last);
                last = pivotIndex - 1;
            }
        }
    }

    /** Partition the list[first...last] around a median-of-three pivot. */
    private int partition(List<CandidateLocation> locations, int first, int last) {
        int pivotIndex = medianOfThree(locations, first, last);
        swap(locations, first, pivotIndex);

        CandidateLocation pivot = locations.get(first);
        int low = first + 1;
        int high = last;

        while (low <= high) {
            while (low <= high && compareByRankingRule(locations.get(low), pivot) <= 0) {
                low++;
            }

            while (low <= high && compareByRankingRule(locations.get(high), pivot) > 0) {
                high--;
            }

            if (low < high) {
                swap(locations, low, high);
                low++;
                high--;
            }
        }

        swap(locations, first, high);
        return high;
    }

    private int medianOfThree(List<CandidateLocation> locations, int first, int last) {
        int mid = first + (last - first) / 2;

        CandidateLocation a = locations.get(first);
        CandidateLocation b = locations.get(mid);
        CandidateLocation c = locations.get(last);

        if (compareByRankingRule(a, b) <= 0) {
            if (compareByRankingRule(b, c) <= 0) {
                return mid;
            } else if (compareByRankingRule(a, c) <= 0) {
                return last;
            } else {
                return first;
            }
        } else {
            if (compareByRankingRule(a, c) <= 0) {
                return first;
            } else if (compareByRankingRule(b, c) <= 0) {
                return last;
            } else {
                return mid;
            }
        }
    }

    private void insertionSort(List<CandidateLocation> locations, int first, int last) {
        for (int i = first + 1; i <= last; i++) {
            CandidateLocation current = locations.get(i);
            int j = i - 1;

            while (j >= first && compareByRankingRule(locations.get(j), current) > 0) {
                locations.set(j + 1, locations.get(j));
                j--;
            }

            locations.set(j + 1, current);
        }
    }

    private void swap(List<CandidateLocation> locations, int i, int j) {
        if (i == j) {
            return;
        }

        CandidateLocation temp = locations.get(i);
        locations.set(i, locations.get(j));
        locations.set(j, temp);
    }
}