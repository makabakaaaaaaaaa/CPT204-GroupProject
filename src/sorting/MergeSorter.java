package sorting;

import java.util.ArrayList;
import java.util.List;

import model.CandidateLocation;

/**
 * Merge sort skeleton implementation for candidate locations.
 */
public class MergeSorter implements Sorter {
    @Override
    public List<CandidateLocation> sort(List<CandidateLocation> locations) {
        /** The method for sorting the numbers */
        if (locations.size() > 1) {
            int mid = locations.size()/2;
            // Merge sort the first half
            List<CandidateLocation> firstHalf = new ArrayList<CandidateLocation>(locations.subList(0, mid));
            sort(firstHalf);

            // Merge sort the second half
            List<CandidateLocation> secondHalf = new ArrayList<CandidateLocation>(locations.subList(mid, locations.size()));
            sort(secondHalf);

            // Merge firstHalf with secondHalf into list
            merge(firstHalf, secondHalf, locations);
        }
        return locations;
    }
    /** Merge two sorted lists */
    private void merge(List < CandidateLocation > locations1, List < CandidateLocation > locations2, List < CandidateLocation > temp)
    {
        int current1 = 0; // Current index in list1
        int current2 = 0; // Current index in list2
        int current3 = 0; // Current index in temp

        while (current1 < locations1.size() && current2 < locations2.size()) {
            if (compareByRankingRule(locations1.get(current1), locations2.get(current2)) <= 0)
                temp.set(current3++, locations1.get(current1++));
            else
                temp.set(current3++, locations2.get(current2++));
        }
        while (current1 < locations1.size())
            temp.set(current3++, locations1.get(current1++));
        while (current2 < locations2.size())
            temp.set(current3++, locations2.get(current2++));
    }
}
