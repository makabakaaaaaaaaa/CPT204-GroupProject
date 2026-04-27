package app;

import java.util.List;
import io.CandidateDataLoader;
import model.CandidateLocation;

/**
 * Coordinates the Task A workflow skeleton.
 */
public class TaskARunner {
    private List<CandidateLocation> candidateLocationsA;
    private List<CandidateLocation> candidateLocationsB;
    private List<CandidateLocation> candidateLocationsC;

    public static void run() {
        TaskARunner taskARunner = new TaskARunner();

        taskARunner.loadCandidateDatasets();
        //print_test
        taskARunner.printDataset();
        //
    }

    public void loadCandidateDatasets() {
        CandidateDataLoader cd = new CandidateDataLoader();
        this.candidateLocationsA = cd.readCandidatesA();
        this.candidateLocationsB = cd.readCandidatesB();
        this.candidateLocationsC = cd.readCandidatesC();
    }

    public void runSorters() {
        // TODO: Execute sorting algorithms for each dataset.
    }

    public void runBenchmarking() {
        // TODO: Benchmark sorting algorithms.
    }

    public void selectTopTen() {
        // TODO: Select top 10 candidate locations.
    }

    public void writeSelectedTargets() {
        // TODO: Write selected targets output.
    }

    //print test
    public void printDataset() {
        System.out.println(candidateLocationsA.size());
        System.out.println(candidateLocationsB.size());

        if (candidateLocationsA.size() > 0 && candidateLocationsB.size() > 0) {
            System.out.println(candidateLocationsA.get(0));
        }
    }
    //

}
