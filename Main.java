package city;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        CityGraph city = new CityGraph();

        try {
            city.loadFromFile("data/city.txt");
        } catch (Exception e) {
            System.out.println("Error loading data/city.txt: " + e.getMessage());
            return;
        }

        while (true) {
            System.out.println("\n==================================================");
            System.out.println("    CIVICROUTE: SMART CITY NETWORK PLANNER");
            System.out.println("==================================================");
            System.out.println("1. Location Directory (Custom Hash Table)");
            System.out.println("2. City Map (Graph Representation & Edits)");
            System.out.println("3. Network Check (BFS & DFS)");
            System.out.println("4. Fibre Network Planner (Kruskal & Prim MST)");
            System.out.println("5. Emergency Dispatch (Dijkstra & Road Closure)");
            System.out.println("6. Fire Station Planner (Floyd-Warshall)");
            System.out.println("0. Exit");
            System.out.print("Select an option: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (Exception e) {
                System.out.println("Invalid input.");
                continue;
            }

            if (choice == 0) {
                System.out.println("Exiting CivicRoute. Goodbye!");
                break;
            }

            switch (choice) {
                case 1:
                    System.out.println("\n[1] Search Location  [2] Add Location  [3] Delete Location  [4] Print Hash Table");
                    System.out.print("Choice: ");
                    String c1 = sc.nextLine().trim();
                    if (c1.equals("1")) {
                        System.out.print("Enter location name: ");
                        String name = sc.nextLine().trim();
                        LocationHashTable.Entry e = city.hashTable.search(name);
                        if (e == null || !city.active[e.index]) {
                            System.out.println("Location not found.");
                        } else {
                            System.out.println("Found: " + e.name + " | Type: " + (e.type == 'H' ? "Hospital" : "Normal") + " | Index: " + e.index);
                            System.out.print("Connected Roads: ");
                            for (CityGraph.Edge edge : city.adjList.get(e.index)) {
                                System.out.print(city.names[edge.dest] + "(" + edge.weight + "km) ");
                            }
                            System.out.println();
                        }
                    } else if (c1.equals("2")) {
                        System.out.print("New location name (no spaces): ");
                        String name = sc.nextLine().trim();
                        System.out.print("Type (H for Hospital, N for Normal): ");
                        char t = sc.nextLine().trim().charAt(0);
                        System.out.println(city.addLocation(name, t) ? "Location added." : "Already exists or full.");
                    } else if (c1.equals("3")) {
                        System.out.print("Location name to delete: ");
                        String name = sc.nextLine().trim();
                        System.out.println(city.deleteLocation(name) ? "Location deleted." : "Location not found.");
                    } else if (c1.equals("4")) {
                        city.hashTable.displayTable();
                    }
                    break;

                case 2:
                    System.out.println("\n[1] Adjacency List  [2] Adjacency Matrix  [3] Add Road  [4] Remove Road  [5] Network Stats");
                    System.out.print("Choice: ");
                    String c2 = sc.nextLine().trim();
                    if (c2.equals("1")) city.displayAdjacencyList();
                    else if (c2.equals("2")) city.displayAdjacencyMatrix();
                    else if (c2.equals("3")) {
                        System.out.print("From location: ");
                        int u = city.getIndex(sc.nextLine().trim());
                        System.out.print("To location: ");
                        int v = city.getIndex(sc.nextLine().trim());
                        System.out.print("Distance (km): ");
                        double w = Double.parseDouble(sc.nextLine().trim());
                        System.out.println(city.addRoad(u, v, w) ? "Road added." : "Invalid locations.");
                    } else if (c2.equals("4")) {
                        System.out.print("From location: ");
                        int u = city.getIndex(sc.nextLine().trim());
                        System.out.print("To location: ");
                        int v = city.getIndex(sc.nextLine().trim());
                        System.out.println(city.removeRoad(u, v) ? "Road removed." : "Road not found.");
                    } else if (c2.equals("5")) city.displayStats();
                    break;

                case 3:
                    System.out.print("Start location for BFS & DFS: ");
                    int s3 = city.getIndex(sc.nextLine().trim());
                    if (s3 == -1) {
                        System.out.println("Location not found.");
                        break;
                    }
                    GraphAlgorithms.runBFS(city, s3);
                    GraphAlgorithms.runDFS(city, s3);
                    GraphAlgorithms.checkConnectivity(city);
                    System.out.print("Destination for fewest-roads path: ");
                    int d3 = city.getIndex(sc.nextLine().trim());
                    if (d3 != -1) GraphAlgorithms.fewestRoadsPath(city, s3, d3);
                    break;

                case 4:
                    System.out.print("Enter central office start location for Prim's MST: ");
                    int s4 = city.getIndex(sc.nextLine().trim());
                    if (s4 == -1) System.out.println("Location not found.");
                    else GraphAlgorithms.runMSTComparison(city, s4);
                    break;

                case 5:
                    System.out.print("Enter emergency location: ");
                    int em = city.getIndex(sc.nextLine().trim());
                    if (em == -1) {
                        System.out.println("Location not found.");
                        break;
                    }
                    System.out.println("\n--- NORMAL DISPATCH ---");
                    double origDist = GraphAlgorithms.dispatchNearestHospital(city, em, -1, -1);

                    System.out.print("\nSimulate a road closure? (y/n): ");
                    if (sc.nextLine().trim().equalsIgnoreCase("y")) {
                        System.out.print("Closed road endpoint 1: ");
                        int u = city.getIndex(sc.nextLine().trim());
                        System.out.print("Closed road endpoint 2: ");
                        int v = city.getIndex(sc.nextLine().trim());
                        System.out.println("\n--- RECALCULATED DISPATCH (WITH ROAD CLOSED) ---");
                        double newDist = GraphAlgorithms.dispatchNearestHospital(city, em, u, v);
                        if (origDist < CityGraph.INF && newDist < CityGraph.INF) {
                            System.out.printf("Extra Distance Due to Closure: +%.2f km\n", (newDist - origDist));
                        }
                    }
                    break;

                case 6:
                    System.out.print("Source location for shortest path query: ");
                    int s6 = city.getIndex(sc.nextLine().trim());
                    System.out.print("Destination location for shortest path query: ");
                    int d6 = city.getIndex(sc.nextLine().trim());
                    GraphAlgorithms.runFloydWarshall(city, s6, d6);
                    break;

                default:
                    System.out.println("Invalid option.");
            }
        }
        sc.close();
    }
}
