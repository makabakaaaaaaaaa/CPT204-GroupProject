package sorting;

import java.util.List;

import model.CandidateLocation;

/**
 * Stores sorting benchmark outcome and related sorted data.
 */
public class SortResult {
    private String datasetName;
    private String algorithmName;
    private long runtime;
    private List<CandidateLocation> sortedLocations;
    private List<CandidateLocation> topTenLocations;

    public SortResult() {
        // TODO: Initialize sort result fields.
    }

    public SortResult(String datasetName, String algorithmName, long runtime,
            List<CandidateLocation> sortedLocations, List<CandidateLocation> topTenLocations) {
        // TODO: Initialize sort result fields with input values.
    }

    public String getDatasetName() {
        // TODO: Return dataset name.
        return null;
    }

    public String getAlgorithmName() {
        // TODO: Return algorithm name.
        return null;
    }

    public long getRuntime() {
        // TODO: Return runtime value.
        return 0;
    }

    public List<CandidateLocation> getSortedLocations() {
        // TODO: Return sorted locations.
        return List.of();
    }

    public List<CandidateLocation> getTopTenLocations() {
        // TODO: Return top ten locations.
        return List.of();
    }
}
