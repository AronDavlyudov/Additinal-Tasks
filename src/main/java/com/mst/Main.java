package com.mst;

import java.util.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("Minimum Spanning Tree with Edge Replacement\n");

        Graph graph = createSampleGraph();
        MSTManager mstManager = new MSTManager(graph);

        mstManager.buildMST();
        List<Graph.Edge> initialMST = mstManager.getMSTEdges();

        displayMST("Initial MST", initialMST, mstManager.getMSTWeight());

        if (!initialMST.isEmpty()) {
            Graph.Edge edgeToRemove = initialMST.get(2);
            System.out.println("Removing edge: " + edgeToRemove);
            System.out.println();

            Graph.Edge replacementEdge = mstManager.removeAndReplaceEdge(edgeToRemove);

            System.out.println();
            if (replacementEdge != null) {
                System.out.println("Replacement edge found: " + replacementEdge);
            } else {
                System.out.println("No replacement edge needed - graph remains connected");
            }
            System.out.println();

            displayMST("New MST", mstManager.getMSTEdges(), mstManager.getMSTWeight());

            System.out.println("Graph connected: " + mstManager.isConnected());
        }
    }

    private static void displayMST(String title, List<Graph.Edge> edges, int weight) {
        System.out.println(title + " Edges:");
        for (int i = 0; i < edges.size(); i++) {
            System.out.println((i + 1) + ". " + edges.get(i));
        }
        System.out.println("Total MST weight: " + weight);
        System.out.println();
    }

    private static Graph createSampleGraph() {
        Graph graph = new Graph(6);

        graph.addUndirectedEdge(0, 1, 4);
        graph.addUndirectedEdge(0, 2, 4);
        graph.addUndirectedEdge(1, 2, 2);
        graph.addUndirectedEdge(2, 3, 3);
        graph.addUndirectedEdge(2, 5, 2);
        graph.addUndirectedEdge(2, 4, 4);
        graph.addUndirectedEdge(3, 4, 3);
        graph.addUndirectedEdge(5, 4, 3);

        return graph;
    }
}