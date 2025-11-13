package com.mst;

import java.util.*;

public class MSTManager {
    private Graph graph;
    private List<Graph.Edge> mstEdges;

    public MSTManager(Graph graph) {
        this.graph = graph;
        this.mstEdges = new ArrayList<>();
    }

    public void buildMST() {
        mstEdges.clear();
        List<Graph.Edge> allEdges = new ArrayList<>(graph.getEdges());
        Collections.sort(allEdges);

        int[] parent = new int[graph.getVertices()];
        int[] rank = new int[graph.getVertices()];

        for (int i = 0; i < graph.getVertices(); i++) {
            parent[i] = i;
            rank[i] = 0;
        }

        for (Graph.Edge edge : allEdges) {
            int root1 = find(parent, edge.src);
            int root2 = find(parent, edge.dest);

            if (root1 != root2) {
                mstEdges.add(edge);
                union(parent, rank, root1, root2);
            }

            if (mstEdges.size() == graph.getVertices() - 1) {
                break;
            }
        }
    }

    private int find(int[] parent, int node) {
        if (parent[node] != node) {
            parent[node] = find(parent, parent[node]);
        }
        return parent[node];
    }

    private void union(int[] parent, int[] rank, int x, int y) {
        int rootX = find(parent, x);
        int rootY = find(parent, y);

        if (rootX != rootY) {
            if (rank[rootX] < rank[rootY]) {
                parent[rootX] = rootY;
            } else if (rank[rootX] > rank[rootY]) {
                parent[rootY] = rootX;
            } else {
                parent[rootY] = rootX;
                rank[rootX]++;
            }
        }
    }

    public List<Graph.Edge> getMSTEdges() {
        return new ArrayList<>(mstEdges);
    }

    public Graph.Edge removeAndReplaceEdge(Graph.Edge edgeToRemove) {
        if (!mstEdges.contains(edgeToRemove)) {
            throw new IllegalArgumentException("Edge not found in MST: " + edgeToRemove);
        }

        mstEdges.remove(edgeToRemove);

        Map<Integer, Set<Integer>> components = findComponents();

        System.out.println("Components after removing edge " + edgeToRemove + ":");
        int componentId = 1;
        for (Set<Integer> component : components.values()) {
            System.out.println("Component " + componentId++ + ": " + component);
        }

        Graph.Edge replacementEdge = findReplacementEdge(components);

        if (replacementEdge != null) {
            mstEdges.add(replacementEdge);
            System.out.println("Replacement edge added: " + replacementEdge);
        } else {
            System.out.println("No suitable replacement edge found");
        }

        return replacementEdge;
    }

    private Map<Integer, Set<Integer>> findComponents() {
        Map<Integer, Set<Integer>> components = new HashMap<>();
        boolean[] visited = new boolean[graph.getVertices()];
        int componentId = 0;

        for (int i = 0; i < graph.getVertices(); i++) {
            if (!visited[i]) {
                Set<Integer> component = new HashSet<>();
                dfs(i, visited, component);
                components.put(componentId++, component);
            }
        }

        return components;
    }

    private void dfs(int node, boolean[] visited, Set<Integer> component) {
        Stack<Integer> stack = new Stack<>();
        stack.push(node);
        visited[node] = true;

        Map<Integer, List<Integer>> adjList = buildAdjacencyList();

        while (!stack.isEmpty()) {
            int current = stack.pop();
            component.add(current);

            if (adjList.containsKey(current)) {
                for (int neighbor : adjList.get(current)) {
                    if (!visited[neighbor]) {
                        visited[neighbor] = true;
                        stack.push(neighbor);
                    }
                }
            }
        }
    }

    private Map<Integer, List<Integer>> buildAdjacencyList() {
        Map<Integer, List<Integer>> adjList = new HashMap<>();
        for (Graph.Edge edge : mstEdges) {
            adjList.computeIfAbsent(edge.src, k -> new ArrayList<>()).add(edge.dest);
            adjList.computeIfAbsent(edge.dest, k -> new ArrayList<>()).add(edge.src);
        }
        return adjList;
    }

    private Graph.Edge findReplacementEdge(Map<Integer, Set<Integer>> components) {
        if (components.size() <= 1) {
            return null;
        }

        List<Set<Integer>> componentList = new ArrayList<>(components.values());

        Graph.Edge bestReplacement = null;
        int minWeight = Integer.MAX_VALUE;

        for (Graph.Edge edge : graph.getEdges()) {
            if (mstEdges.contains(edge)) {
                continue;
            }

            int srcComponent = findComponent(edge.src, componentList);
            int destComponent = findComponent(edge.dest, componentList);

            if (srcComponent != destComponent && srcComponent != -1 && destComponent != -1) {
                if (edge.weight < minWeight) {
                    minWeight = edge.weight;
                    bestReplacement = edge;
                }
            }
        }

        return bestReplacement;
    }

    private int findComponent(int node, List<Set<Integer>> componentList) {
        for (int i = 0; i < componentList.size(); i++) {
            if (componentList.get(i).contains(node)) {
                return i;
            }
        }
        return -1;
    }

    public int getMSTWeight() {
        return mstEdges.stream().mapToInt(edge -> edge.weight).sum();
    }

    public boolean isConnected() {
        return findComponents().size() == 1;
    }
}