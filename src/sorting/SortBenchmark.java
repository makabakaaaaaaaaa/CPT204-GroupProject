package sorting;

import java.util.List;

import model.CandidateLocation;

/**
 * Defines benchmarking method signatures for sort performance evaluation.
 */
public class SortBenchmark {
    public SortResult measureRuntime(String datasetName, String algorithmName, Sorter sorter,
            List<CandidateLocation> input) {
        // TODO: Measure sorter runtime and return a benchmark result.
        return null;
    }

    public List<SortResult> runRepeatedTests(String datasetName, String algorithmName, Sorter sorter,
            List<CandidateLocation> input, int repetitions) {
        // TODO: Run repeated benchmark tests.
        return List.of();
    }
}
