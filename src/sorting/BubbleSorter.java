package sorting;

import java.util.List;
import model.CandidateLocation;

/**
 * Bubble sort skeleton implementation for candidate locations.
 */
public class BubbleSorter implements Sorter {
    @Override
    public List<CandidateLocation> sort(List<CandidateLocation> locations) {
            boolean needNextPass = true;
            CandidateLocation temp;
            for (int k = 1; k < locations.size() && needNextPass; k++) {
                // Array may be sorted and next pass not needed
                needNextPass = false;
                for (int i = 0; i < locations.size() - k; i++) {
                    if (compareByRankingRule(locations.get(i), locations.get(i + 1)) > 0) {
                        // Swap list[i] with list[i + 1]
                        temp = locations.get(i);
                        locations.set(i,locations.get(i + 1));
                        locations.set(i + 1, temp);

                        needNextPass = true; // Next pass still needed
                    }
                }
            }
        return locations;
    }
}



