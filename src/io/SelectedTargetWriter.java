package io;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import model.CandidateLocation;

/**
 * Defines selected target writing entry points for Task A output.
 */
public class SelectedTargetWriter {
    public void writeSelectedTargets(String filePath, List<CandidateLocation> selectedTopTenA,
    List<CandidateLocation> selectedTopTenB, List<CandidateLocation> selectedTopTenC){
        try(PrintWriter writer = new PrintWriter(new FileWriter(filePath))){
            writer.println("dataset,rank,location_id,priority_score");

            writeOneDataset(writer, "A", selectedTopTenA);
            writeOneDataset(writer, "B", selectedTopTenB);
            writeOneDataset(writer, "C", selectedTopTenC);
        }catch (IOException e){
            System.out.println("Error writing file:" + filePath);
            e.printStackTrace();
        }
    }

    private void writeOneDataset(PrintWriter writer, String datasetName, List<CandidateLocation> selectedTopTen) {
        for(int i = 0; i < selectedTopTen.size(); i++){
            CandidateLocation candidateLocation = selectedTopTen.get(i);
            int rank = i + 1;

            writer.println(datasetName + "," + rank + ","
                    + candidateLocation.getLocationId() + ","
                    + candidateLocation.getPriorityScore());
        }
    }
}
