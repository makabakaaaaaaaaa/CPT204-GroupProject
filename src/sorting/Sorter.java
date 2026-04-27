package sorting;

import java.util.List;

import model.CandidateLocation;

/**
 * Defines a sorting contract for candidate locations.
 */
public interface Sorter {
    List<CandidateLocation> sort(List<CandidateLocation> locations);
    /**
     * Common ranking rule:
     * 1. Higher priorityScore comes first.
     * 2. If priorityScore is equal, smaller locationId comes first.
     */
   default int compareByRankingRule(CandidateLocation first, CandidateLocation second){
       if(first.getPriorityScore() > second.getPriorityScore()){
           return -1;
       }
       if(first.getPriorityScore() < second.getPriorityScore()){
           return 1;
       }
       return first.getLocationId().compareTo(second.getLocationId());
   }
}
