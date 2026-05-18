package sorting;

import java.util.List;
import java.util.ArrayList;

import model.CandidateLocation;

/**
 * Defines benchmarking method signatures for sort performance evaluation.
 */
public class SortBenchmark {
    public SortResult measureRuntime(String datasetName, String algorithmName, Sorter sorter, List<CandidateLocation> input) {
        int warmUpRuns = 5;
        int repetitions = 3;

        for (int i = 0; i < warmUpRuns; i++) {
            List<CandidateLocation> warmUpCopy = new ArrayList<>(input);
            sorter.sort(warmUpCopy);
        }

        Long totalRuntime = 0L;
        List<CandidateLocation> finalSortedLocations = null;
        List<CandidateLocation> finalTopTen = null;

        for (int i = 0; i < repetitions; i++) {
            List<CandidateLocation> copy = new ArrayList<>(input);

            long startTime = System.nanoTime();
            List<CandidateLocation> sortedLocations = sorter.sort(copy);
            long endTime = System.nanoTime();

            long runtime = endTime - startTime;
            totalRuntime += runtime;

            finalSortedLocations = sortedLocations;
            finalTopTen = extractTopTen(sortedLocations);
        }

        long averageRuntime = totalRuntime / repetitions;

        SortResult result = new SortResult(datasetName, algorithmName, averageRuntime, finalSortedLocations, finalTopTen);
        return result;
    }
    
    private List<CandidateLocation> extractTopTen(List<CandidateLocation> locations){
        List<CandidateLocation> topTen = new ArrayList<>();

        int limit = Math.min(10, locations.size());
        for (int i = 0; i < limit; i++) {
            topTen.add(locations.get(i));
        }
        return topTen;
    }
}
