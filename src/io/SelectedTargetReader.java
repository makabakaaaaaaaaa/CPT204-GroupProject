package io;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import model.CandidateLocation;

/**
 * Defines selected target reading entry points for Task B input.
 */
public class SelectedTargetReader {
    public List<CandidateLocation> readSelectedTargets(String filePath) {
        List<CandidateLocation> SelectedTargets = new ArrayList<>();
        String line;
        String csvSplitBy = ",";
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            reader.readLine();

            while((line = reader.readLine()) != null) {
                String[] parts = line.split(csvSplitBy);
                String locationId = parts[2].trim();
                double priorityScore = Double.parseDouble(parts[3].trim());

                CandidateLocation candidate = new CandidateLocation(locationId, priorityScore);
                SelectedTargets.add(candidate);
            }
        } catch (IOException e) {
            System.out.println("Error while reading from file: " + filePath);
            e.printStackTrace();
        }
        return SelectedTargets;
    }
}
