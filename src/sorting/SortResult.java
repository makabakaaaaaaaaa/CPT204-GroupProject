package sorting;

import java.util.ArrayList;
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
        this.datasetName = "";
        this.algorithmName = "";
        this.runtime = 0;
        this.sortedLocations = new ArrayList<>();
        this.topTenLocations = new ArrayList<>();
    }

    public SortResult(String datasetName, String algorithmName, long runtime,
            List<CandidateLocation> sortedLocations, List<CandidateLocation> topTenLocations) {
        this.datasetName = datasetName;
        this.algorithmName = algorithmName;
        this.runtime = runtime;
        this.sortedLocations = new ArrayList<>(sortedLocations);
        this.topTenLocations = new ArrayList<>(topTenLocations);
    }

    public String getDatasetName() {
        return this.datasetName;
    }

    public String getAlgorithmName() {
        return this.algorithmName;
    }

    public long getRuntime() {
        return this.runtime;
    }

    public List<CandidateLocation> getSortedLocations() {
        return this.sortedLocations;
    }

    public List<CandidateLocation> getTopTenLocations() {
        return this.topTenLocations;
    }

    @Override
    public String toString() {
        return "SortResult [datasetName=" + datasetName
                + ", algorithmName=" + algorithmName
                + ", runtime=" + runtime
                + ", topTenLocations=" + topTenLocations
                + "]";

    }
}
