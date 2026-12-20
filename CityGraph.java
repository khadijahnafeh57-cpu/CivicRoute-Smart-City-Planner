package city;

import java.io.*;
import java.util.*;

public class CityGraph {
    public static class Edge {
        public int src, dest;
        public double weight;

        public Edge(int src, int dest, double weight) {
            this.src = src;
            this.dest = dest;
            this.weight = weight;
        }
    }

    public static final double INF = 1e9;
    private static final int MAX_NODES = 50;

    public int numLocations;
    public String[] names;
    public char[] types;
    public boolean[] active;
    public List<List<Edge>> adjList;
    public double[][] adjMatrix;
    public LocationHashTable hashTable;

    public CityGraph() {
        names = new String[MAX_NODES];
        types = new char[MAX_NODES];
        active = new boolean[MAX_NODES];
        adjList = new ArrayList<>();
        adjMatrix = new double[MAX_NODES][MAX_NODES];
        hashTable = new LocationHashTable(23);

        for (int i = 0; i < MAX_NODES; i++) {
            adjList.add(new ArrayList<>());
            Arrays.fill(adjMatrix[i], INF);
            adjMatrix[i][i] = 0;
        }
    }

    public void loadFromFile(String filePath) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(filePath));
        String[] firstLine = br.readLine().trim().split("\\s+");
        int n = Integer.parseInt(firstLine[0]);
        int m = Integer.parseInt(firstLine[1]);

        for (int i = 0; i < n; i++) {
            String[] parts = br.readLine().trim().split("\\s+");
            addLocation(parts[0], parts[1].charAt(0));
        }

        for (int i = 0; i < m; i++) {
            String[] parts = br.readLine().trim().split("\\s+");
            int u = getIndex(parts[0]);
            int v = getIndex(parts[1]);
            double w = Double.parseDouble(parts[2]);
            if (u != -1 && v != -1) {
                addRoad(u, v, w);
            }
        }
        br.close();
    }

    public int getIndex(String name) {
        LocationHashTable.Entry e = hashTable.search(name);
        return (e != null && active[e.index]) ? e.index : -1;
    }

    public boolean addLocation(String name, char type) {
        if (getIndex(name) != -1 || numLocations >= MAX_NODES) return false;
        int idx = numLocations++;
        names[idx] = name;
        types[idx] = Character.toUpperCase(type);
        active[idx] = true;
        hashTable.insert(name, idx, types[idx]);
        return true;
    }

    public boolean deleteLocation(String name) {
        int idx = getIndex(name);
        if (idx == -1) return false;
        active[idx] = false;
        hashTable.delete(name);
        adjList.get(idx).clear();
        for (int i = 0; i < numLocations; i++) {
            final int target = idx;
            adjList.get(i).removeIf(e -> e.dest == target);
            adjMatrix[idx][i] = INF;
            adjMatrix[i][idx] = INF;
        }
        adjMatrix[idx][idx] = 0;
        return true;
    }

    public boolean addRoad(int u, int v, double weight) {
        if (u == -1 || v == -1 || u == v || !active[u] || !active[v]) return false;
        removeRoad(u, v); // prevent duplicates
        adjList.get(u).add(new Edge(u, v, weight));
        adjList.get(v).add(new Edge(v, u, weight));
        adjMatrix[u][v] = weight;
        adjMatrix[v][u] = weight;
        return true;
    }

    public boolean removeRoad(int u, int v) {
        if (u == -1 || v == -1) return false;
        boolean removed = adjList.get(u).removeIf(e -> e.dest == v);
        adjList.get(v).removeIf(e -> e.dest == u);
        adjMatrix[u][v] = INF;
        adjMatrix[v][u] = INF;
        return removed;
    }

    public void displayAdjacencyList() {
        System.out.println("\n--- CITY MAP: ADJACENCY LIST ---");
        for (int i = 0; i < numLocations; i++) {
            if (!active[i]) continue;
            System.out.printf("%-26s [%c] -> ", names[i], types[i]);
            List<Edge> edges = adjList.get(i);
            for (int j = 0; j < edges.size(); j++) {
                Edge e = edges.get(j);
                System.out.print(names[e.dest] + " (" + e.weight + " km)");
                if (j < edges.size() - 1) System.out.print(", ");
            }
            System.out.println();
        }
    }

    public void displayAdjacencyMatrix() {
        System.out.println("\n--- CITY MAP: ADJACENCY MATRIX (km) ---");
        System.out.printf("%-14s", "");
        for (int i = 0; i < numLocations; i++) {
            if (active[i]) System.out.printf("%-8s", shortName(names[i]));
        }
        System.out.println();

        for (int i = 0; i < numLocations; i++) {
            if (!active[i]) continue;
            System.out.printf("%-14s", shortName(names[i]));
            for (int j = 0; j < numLocations; j++) {
                if (!active[j]) continue;
                if (adjMatrix[i][j] >= INF) System.out.printf("%-8s", "-");
                else System.out.printf("%-8.1f", adjMatrix[i][j]);
            }
            System.out.println();
        }
    }

    public void displayStats() {
        int activeLocs = 0;
        int degreeSum = 0;
        int busiestIdx = -1;
        int maxDeg = -1;

        for (int i = 0; i < numLocations; i++) {
            if (!active[i]) continue;
            activeLocs++;
            int deg = adjList.get(i).size();
            degreeSum += deg;
            if (deg > maxDeg) {
                maxDeg = deg;
                busiestIdx = i;
            }
        }
        System.out.println("\n--- NETWORK STATISTICS ---");
        System.out.println("Total Active Locations : " + activeLocs);
        System.out.println("Total Two-Way Roads    : " + (degreeSum / 2));
        if (busiestIdx != -1) {
            System.out.println("Busiest Junction       : " + names[busiestIdx] + " (" + maxDeg + " connected roads)");
        }
    }

    public static String shortName(String s) {
        return s.length() <= 6 ? s : s.substring(0, 6);
    }
}
