package app;

import java.util.List;
import java.util.ArrayList;

import io.SelectedTargetWriter;
import sorting.BubbleSorter;
import sorting.QuickSorter;
import sorting.MergeSorter;
import sorting.SortBenchmark;
import sorting.SortResult;
import sorting.Sorter;
import io.CandidateDataLoader;
import model.CandidateLocation;

/**
 * Coordinates the Task A workflow skeleton.
 */
public class TaskARunner {
    private List<CandidateLocation> candidateLocationsA;
    private List<CandidateLocation> candidateLocationsB;
    private List<CandidateLocation> candidateLocationsC;

    private List<SortResult> sortResults = new ArrayList<>();

    private List<CandidateLocation> selectedTopTenA;
    private List<CandidateLocation> selectedTopTenB;
    private List<CandidateLocation> selectedTopTenC;

    public static void run() {
        TaskARunner taskARunner = new TaskARunner();

        taskARunner.loadCandidateDatasets();
        taskARunner.runBenchmarking();

        taskARunner.printBenchmarkResults();

        taskARunner.validateTopTenConsistency();
        taskARunner.selectTopTen();

        taskARunner.writeSelectedTargets();
    }


    public void loadCandidateDatasets() {
        CandidateDataLoader cd = new CandidateDataLoader();
        this.candidateLocationsA = cd.readCandidatesA();
        this.candidateLocationsB = cd.readCandidatesB();
        this.candidateLocationsC = cd.readCandidatesC();
    }

    public void runBenchmarking() {
        SortBenchmark sortBenchmark = new SortBenchmark();

        Sorter bubbleSorter = new BubbleSorter();
        Sorter quickSorter = new QuickSorter();
        Sorter mergeSorter = new MergeSorter();

        sortResults.add(sortBenchmark.measureRuntime("A", "Bubble Sort", bubbleSorter, candidateLocationsA));
        sortResults.add(sortBenchmark.measureRuntime("A", "Quick Sort", quickSorter, candidateLocationsA));
        sortResults.add(sortBenchmark.measureRuntime("A", "Merge Sort", mergeSorter, candidateLocationsA));

        sortResults.add(sortBenchmark.measureRuntime("B", "Bubble Sort", bubbleSorter, candidateLocationsB));
        sortResults.add(sortBenchmark.measureRuntime("B", "Quick Sort", quickSorter, candidateLocationsB));
        sortResults.add(sortBenchmark.measureRuntime("B", "Merge Sort", mergeSorter, candidateLocationsB));

        sortResults.add(sortBenchmark.measureRuntime("C", "Bubble Sort", bubbleSorter, candidateLocationsC));
        sortResults.add(sortBenchmark.measureRuntime("C", "Quick Sort", quickSorter, candidateLocationsC));
        sortResults.add(sortBenchmark.measureRuntime("C", "Merge Sort", mergeSorter, candidateLocationsC));
    }

    public void validateTopTenConsistency() {
        validateDatasetTopTen("A");
        validateDatasetTopTen("B");
        validateDatasetTopTen("C");
    }

    public void selectTopTen() {
        this.selectedTopTenA = requireResult("A", "Merge Sort").getTopTenLocations();
        this.selectedTopTenB = requireResult("B", "Merge Sort").getTopTenLocations();
        this.selectedTopTenC = requireResult("C", "Merge Sort").getTopTenLocations();
    }

    public void writeSelectedTargets() {
        SelectedTargetWriter write = new SelectedTargetWriter();

        write.writeSelectedTargets(
                "output/selected_targets.csv",
                selectedTopTenA,
                selectedTopTenB,
                selectedTopTenC
        );
    }


    private SortResult findResult(String datasetName, String algorithmName) {
        for (SortResult result : sortResults) {
            if (result.getDatasetName().equals(datasetName)
                    && result.getAlgorithmName().equals(algorithmName)) {
                return result;
            }
        }

        return null;
    }

    private SortResult requireResult(String datasetName, String algorithmName) {
        SortResult result = findResult(datasetName, algorithmName);

        if (result == null) {
            throw new IllegalStateException(
                    "Missing result for Dataset " + datasetName + " using " + algorithmName
            );
        }

        return result;
    }

    private boolean sameTopTen(List<CandidateLocation> first, List<CandidateLocation> second) {
        if (first.size() != second.size()) {
            return false;
        }

        for (int i = 0; i < first.size(); i++) {
            CandidateLocation a = first.get(i);
            CandidateLocation b = second.get(i);

            if (!a.getLocationId().equals(b.getLocationId())) {
                return false;
            }

            if (a.getPriorityScore() != b.getPriorityScore()) {
                return false;
            }
        }

        return true;
    }

    private void validateDatasetTopTen(String datasetName) {
        SortResult bubble = findResult(datasetName, "Bubble Sort");
        SortResult quick = findResult(datasetName, "Quick Sort");
        SortResult merge = findResult(datasetName, "Merge Sort");

        if (bubble == null || quick == null || merge == null) {
            throw new IllegalStateException("Missing sort result for Dataset " + datasetName);
        }

        if (bubble.getTopTenLocations().size() != 10
                || quick.getTopTenLocations().size() != 10
                || merge.getTopTenLocations().size() != 10) {
            throw new IllegalStateException("Top 10 result size is not 10 for Dataset " + datasetName);
        }

        boolean bubbleMatchesQuick = sameTopTen(bubble.getTopTenLocations(), quick.getTopTenLocations());
        boolean quickMatchesMerge = sameTopTen(quick.getTopTenLocations(), merge.getTopTenLocations());

        if (!bubbleMatchesQuick || !quickMatchesMerge) {
            throw new IllegalStateException("Top 10 results are inconsistent for Dataset " + datasetName);
        }

        System.out.println("Dataset " + datasetName + " Top 10 consistency check passed.");
    }

    public void printBenchmarkResults() {
        for (SortResult result : sortResults) {
            System.out.println("Dataset: " + result.getDatasetName());
            System.out.println("Algorithm: " + result.getAlgorithmName());
            System.out.println("Runtime: " + result.getRuntime() + " ns");
            System.out.println("Top 10: " + result.getTopTenLocations());
            System.out.println("--------------------------------");
        }
    }
}
