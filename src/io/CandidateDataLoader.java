package io;

import java.io.IOException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

import model.CandidateLocation;

/**
 * Defines candidate dataset loading entry points for Task A inputs.
 */
public class CandidateDataLoader {
    public List<CandidateLocation> readCandidatesA() {
        return readFromFile("src/data/candidates_A.csv");
    }

    public List<CandidateLocation> readCandidatesB() {
        return readFromFile("src/data/candidates_B.csv");
    }

    public List<CandidateLocation> readCandidatesC() {
        return readFromFile("src/data/candidates_C.csv");
    }

    private List<CandidateLocation> readFromFile(String filePath) {
        List<CandidateLocation> candidates = new ArrayList<>();
        String line;
        String csvSplitBy = ",";
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            reader.readLine();

            while((line = reader.readLine()) != null) {
                String[] parts = line.split(csvSplitBy);
                String locationId = parts[0].trim();
                double priorityScore = Double.parseDouble(parts[1].trim());

                CandidateLocation candidate = new CandidateLocation(locationId, priorityScore);
                candidates.add(candidate);
            }
        } catch (IOException e) {
            System.out.println("Error while reading from file: " + filePath);
            e.printStackTrace();
        }
        return candidates;
    }
}
