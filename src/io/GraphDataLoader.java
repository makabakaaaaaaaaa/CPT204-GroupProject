package io;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;


import model.Edge;

/**
 * Defines graph dataset loading entry points for path data.
 */
public class GraphDataLoader {
    private List<String> indexToNode = new ArrayList<>();
    private Map<String, Integer> nodeToIndex = new HashMap<>();

    public List<Edge> readPaths(String filePath) {
        List<Edge> edges = new ArrayList<Edge>();
        String line;
        String csvSplitBy = ",";

        Set<String> nodeSet = new LinkedHashSet<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            reader.readLine();

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(csvSplitBy);
                nodeSet.add(parts[0].trim());
                nodeSet.add(parts[1].trim());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        indexToNode = new ArrayList<>(nodeSet);
        nodeToIndex = new HashMap<>();
        for (int i = 0; i < indexToNode.size(); i++) {
            nodeToIndex.put(indexToNode.get(i), i);
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(csvSplitBy);
                String fromId = parts[0].trim();
                String toId = parts[1].trim();
                double weight = Double.parseDouble(parts[2].trim());

                int u = nodeToIndex.get(fromId);
                int v = nodeToIndex.get(toId);

                edges.add(new Edge(u, v, weight));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return edges;
    }

    public List<String> getIndexToNode() {
        return indexToNode;
    }

    public Map<String, Integer> getNodeToIndex() {
        return nodeToIndex;
    }
}
