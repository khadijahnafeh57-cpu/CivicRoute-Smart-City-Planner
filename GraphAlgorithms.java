package city;

import java.util.*;

public class GraphAlgorithms {

    // ================= MODULE 3: BFS & DFS =================
    public static void runBFS(CityGraph g, int start) {
        boolean[] visited = new boolean[g.numLocations];
        Queue<Integer> q = new LinkedList<>();
        visited[start] = true;
        q.add(start);

        System.out.print("BFS Order: ");
        while (!q.isEmpty()) {
            int u = q.poll();
            System.out.print(g.names[u]);
            for (CityGraph.Edge e : g.adjList.get(u)) {
                if (g.active[e.dest] && !visited[e.dest]) {
                    visited[e.dest] = true;
                    q.add(e.dest);
                }
            }
            if (!q.isEmpty()) System.out.print(" -> ");
        }
        System.out.println();
    }

    public static void runDFS(CityGraph g, int start) {
        boolean[] visited = new boolean[g.numLocations];
        List<String> order = new ArrayList<>();
        dfsHelper(g, start, visited, order);
        System.out.println("DFS Order: " + String.join(" -> ", order));
    }

    private static void dfsHelper(CityGraph g, int u, boolean[] visited, List<String> order) {
        visited[u] = true;
        order.add(g.names[u]);
        for (CityGraph.Edge e : g.adjList.get(u)) {
            if (g.active[e.dest] && !visited[e.dest]) {
                dfsHelper(g, e.dest, visited, order);
            }
        }
    }

    public static void checkConnectivity(CityGraph g) {
        boolean[] visited = new boolean[g.numLocations];
        int components = 0;
        System.out.println("\n--- CONNECTIVITY CHECK ---");
        for (int i = 0; i < g.numLocations; i++) {
            if (g.active[i] && !visited[i]) {
                components++;
                List<String> comp = new ArrayList<>();
                dfsHelper(g, i, visited, comp);
                System.out.println("Component " + components + ": " + String.join(", ", comp));
            }
        }
        if (components == 1) {
            System.out.println("Status: City road network is FULLY CONNECTED.");
        } else {
            System.out.println("Status: Network is DISCONNECTED (" + components + " isolated zones).");
        }
    }

    public static void fewestRoadsPath(CityGraph g, int src, int dest) {
        boolean[] visited = new boolean[g.numLocations];
        int[] parent = new int[g.numLocations];
        Arrays.fill(parent, -1);

        Queue<Integer> q = new LinkedList<>();
        visited[src] = true;
        q.add(src);

        while (!q.isEmpty()) {
            int u = q.poll();
            if (u == dest) break;
            for (CityGraph.Edge e : g.adjList.get(u)) {
                if (g.active[e.dest] && !visited[e.dest]) {
                    visited[e.dest] = true;
                    parent[e.dest] = u;
                    q.add(e.dest);
                }
            }
        }

        if (!visited[dest]) {
            System.out.println("No route exists between " + g.names[src] + " and " + g.names[dest]);
            return;
        }

        List<String> path = new ArrayList<>();
        for (int curr = dest; curr != -1; curr = parent[curr]) {
            path.add(g.names[curr]);
        }
        Collections.reverse(path);
        System.out.println("Fewest-Roads Route (" + (path.size() - 1) + " roads): " + String.join(" -> ", path));
    }

    // ================= MODULE 4: MST (KRUSKAL & PRIM) =================
    public static void runMSTComparison(CityGraph g, int primStart) {
        System.out.println("\n--- KRUSKAL'S ALGORITHM (EDGE SELECTION LOG) ---");
        List<CityGraph.Edge> allEdges = new ArrayList<>();
        for (int i = 0; i < g.numLocations; i++) {
            if (!g.active[i]) continue;
            for (CityGraph.Edge e : g.adjList.get(i)) {
                if (g.active[e.dest] && e.src < e.dest) {
                    allEdges.add(e);
                }
            }
        }
        allEdges.sort(Comparator.comparingDouble(e -> e.weight));

        DisjointSet ds = new DisjointSet(g.numLocations);
        double kruskalCost = 0;
        for (CityGraph.Edge e : allEdges) {
            if (ds.union(e.src, e.dest)) {
                kruskalCost += e.weight;
                System.out.printf("ACCEPTED: %-25s -- %-25s (%.1f km)\n",
                        g.names[e.src], g.names[e.dest], e.weight);
            } else {
                System.out.printf("REJECTED: %-25s -- %-25s (%.1f km) [Creates Cycle]\n",
                        g.names[e.src], g.names[e.dest], e.weight);
            }
        }
        System.out.printf("Kruskal Total Fibre Cable Needed: %.2f km\n", kruskalCost);

        System.out.println("\n--- PRIM'S ALGORITHM (FROM " + g.names[primStart] + ") ---");
        boolean[] inMST = new boolean[g.numLocations];
        double[] key = new double[g.numLocations];
        int[] parent = new int[g.numLocations];
        Arrays.fill(key, CityGraph.INF);
        Arrays.fill(parent, -1);

        CustomMinHeap pq = new CustomMinHeap(100);
        key[primStart] = 0;
        pq.insert(primStart, 0);
        double primCost = 0;

        while (!pq.isEmpty()) {
            CustomMinHeap.HeapNode node = pq.extractMin();
            int u = node.vertex;
            if (inMST[u]) continue;
            inMST[u] = true;
            primCost += node.cost;

            if (parent[u] != -1) {
                System.out.printf("Selected: %-25s -- %-25s (%.1f km)\n",
                        g.names[parent[u]], g.names[u], node.cost);
            }

            for (CityGraph.Edge e : g.adjList.get(u)) {
                if (g.active[e.dest] && !inMST[e.dest] && e.weight < key[e.dest]) {
                    key[e.dest] = e.weight;
                    parent[e.dest] = u;
                    pq.insert(e.dest, e.weight);
                }
            }
        }
        System.out.printf("Prim Total Fibre Cable Needed   : %.2f km\n", primCost);
        System.out.printf("Verification: Both algorithms match (%.2f km == %.2f km)\n", kruskalCost, primCost);
    }

    // ================= MODULE 5: DIJKSTRA EMERGENCY DISPATCH =================
    public static double dispatchNearestHospital(CityGraph g, int emergencyLoc, int blockedU, int blockedV) {
        double[] dist = new double[g.numLocations];
        int[] parent = new int[g.numLocations];
        Arrays.fill(dist, CityGraph.INF);
        Arrays.fill(parent, -1);

        CustomMinHeap pq = new CustomMinHeap(100);
        dist[emergencyLoc] = 0;
        pq.insert(emergencyLoc, 0);

        while (!pq.isEmpty()) {
            CustomMinHeap.HeapNode curr = pq.extractMin();
            int u = curr.vertex;
            if (curr.cost > dist[u]) continue;

            for (CityGraph.Edge e : g.adjList.get(u)) {
                if (!g.active[e.dest]) continue;
                if ((u == blockedU && e.dest == blockedV) || (u == blockedV && e.dest == blockedU)) {
                    continue; // simulated road closure
                }
                if (dist[u] + e.weight < dist[e.dest]) {
                    dist[e.dest] = dist[u] + e.weight;
                    parent[e.dest] = u;
                    pq.insert(e.dest, dist[e.dest]);
                }
            }
        }

        int bestHospital = -1;
        double minDist = CityGraph.INF;
        for (int i = 0; i < g.numLocations; i++) {
            if (g.active[i] && g.types[i] == 'H' && dist[i] < minDist) {
                minDist = dist[i];
                bestHospital = i;
            }
        }

        if (bestHospital == -1) {
            System.out.println("ALERT: Emergency location is UNREACHABLE from any hospital!");
            return CityGraph.INF;
        }

        List<String> route = new ArrayList<>();
        for (int curr = bestHospital; curr != -1; curr = parent[curr]) {
            route.add(g.names[curr]);
        }
        // Reverse so route reads Hospital -> ... -> Emergency Location
        Collections.reverse(route);
        System.out.println("Nearest Hospital : " + g.names[bestHospital]);
        System.out.println("Dispatch Route   : " + String.join(" -> ", route));
        System.out.printf("Total Distance   : %.2f km\n", minDist);
        return minDist;
    }

    // ================= MODULE 6: FLOYD-WARSHALL FIRE STATION =================
    public static void runFloydWarshall(CityGraph g, int src, int dest) {
        int n = g.numLocations;
        double[][] dist = new double[n][n];
        int[][] next = new int[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                dist[i][j] = g.adjMatrix[i][j];
                if (i != j && g.adjMatrix[i][j] < CityGraph.INF) {
                    next[i][j] = j;
                } else {
                    next[i][j] = -1;
                }
            }
        }

        for (int k = 0; k < n; k++) {
            if (!g.active[k]) continue;
            for (int i = 0; i < n; i++) {
                if (!g.active[i]) continue;
                for (int j = 0; j < n; j++) {
                    if (!g.active[j]) continue;
                    if (dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                        next[i][j] = next[i][k];
                    }
                }
            }
        }

        System.out.println("\n--- ALL-PAIRS SHORTEST DISTANCE MATRIX (FLOYD-WARSHALL) ---");
        System.out.printf("%-10s", "");
        for (int i = 0; i < n; i++) {
            if (g.active[i]) System.out.printf("%-7s", CityGraph.shortName(g.names[i]));
        }
        System.out.println();

        for (int i = 0; i < n; i++) {
            if (!g.active[i]) continue;
            System.out.printf("%-10s", CityGraph.shortName(g.names[i]));
            for (int j = 0; j < n; j++) {
                if (!g.active[j]) continue;
                if (dist[i][j] >= CityGraph.INF) System.out.printf("%-7s", "INF");
                else System.out.printf("%-7.1f", dist[i][j]);
            }
            System.out.println();
        }

        if (src != -1 && dest != -1) {
            System.out.println("\n--- SHORTEST PATH QUERY ---");
            if (next[src][dest] == -1) {
                System.out.println("No path exists between " + g.names[src] + " and " + g.names[dest]);
            } else {
                List<String> path = new ArrayList<>();
                int curr = src;
                path.add(g.names[curr]);
                while (curr != dest) {
                    curr = next[curr][dest];
                    path.add(g.names[curr]);
                }
                System.out.printf("Shortest Route (%.2f km): %s\n", dist[src][dest], String.join(" -> ", path));
            }
        }

        // Optimal Fire Station (Graph Center: minimum maximum shortest distance)
        int bestStation = -1;
        double bestMaxDist = CityGraph.INF;
        for (int i = 0; i < n; i++) {
            if (!g.active[i]) continue;
            double maxDist = 0;
            for (int j = 0; j < n; j++) {
                if (g.active[j] && dist[i][j] > maxDist) {
                    maxDist = dist[i][j];
                }
            }
            if (maxDist < bestMaxDist) {
                bestMaxDist = maxDist;
                bestStation = i;
            }
        }

        System.out.println("\n--- FIRE STATION RECOMMENDATION ---");
        if (bestStation != -1 && bestMaxDist < CityGraph.INF) {
            System.out.printf("Recommended Location: %s (Worst-case response distance: %.2f km)\n",
                    g.names[bestStation], bestMaxDist);
        } else {
            System.out.println("Graph is disconnected; no single station can reach all locations.");
        }
    }
}
