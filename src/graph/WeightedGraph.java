package graph;

import java.util.*;

import model.Edge;

/**
 * Represents an undirected weighted graph structure.
 */
public class WeightedGraph {
    private List<Edge> [] neighbors;

    public WeightedGraph(int numNodes) {
        neighbors = new ArrayList[numNodes];
        for (int i = 0; i < numNodes; i++) {
            neighbors[i] = new ArrayList<>();
        }
    }

    public void addUndirectedEdge(int from, int to, double weight) {
        Edge e = new Edge(from, to, weight);
        if (!neighbors[from].contains(e)) {
            neighbors[from].add(e);
        }

        Edge reverse = new Edge(to, from, weight);
        if (!neighbors[to].contains(reverse)) {
            neighbors[to].add(reverse);
        }
    }

    public List<Edge> getNeighbors(int nodeID) {
        if(nodeID < 0 || nodeID >= neighbors.length) {
            return List.of();
        }
        return neighbors[nodeID];
    }

    public boolean containsLocation(int nodeID) {
        return nodeID >= 0 && nodeID < neighbors.length;
    }

    public int getSize(){
        return neighbors.length;
    }
}
