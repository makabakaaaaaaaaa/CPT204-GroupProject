package sorting;

import java.util.List;

import model.CandidateLocation;

/**
 * Defines a sorting contract for candidate locations.
 */
public interface Sorter {
    List<CandidateLocation> sort(List<CandidateLocation> locations);

    int compareByRankingRule(CandidateLocation first, CandidateLocation second);
}
