# CivicRoute: Smart City Network Planner
**Name:** Khadija Nafeh
**Roll No:** 72 (B)
**Course:** Data Structures Lab (CS-216L)  

A menu-driven Java console application built for the Data Structures Lab Mini Project...

A menu-driven Java console application built for the Data Structures Lab Mini Project. It models a 15-location, 25-road city road network as an undirected weighted graph using custom-built data structures (Polynomial Hash Table, Disjoint Set, and Binary Min-Heap) to solve emergency dispatch, fibre optic network, and fire station placement problems.

## City Graph Diagram
![City Graph](city_graph%20.drawio.png)

## How to Run
1. Open the `CivicRoute` project in Eclipse (or any Java IDE).
2. Ensure `data/city.txt` is located in the project root directory.
3. Run `src/city/Main.java` and select options `1` to `6` from the console menu.

## Console Outputs (All 6 Modules)

### Main Menu & Module 1: Location Directory (Custom Hash Table)
![Module 1](M1.png)
![Module 1 Table](M2.png)

### Module 2: City Map (Adjacency List, Matrix & Stats)
![Module 2](M3.png)

### Module 3: Network Check (BFS, DFS & Connectivity)
![Module 3](M4.png)

### Module 4: Fibre Network Planner (Kruskal & Prim MST)
![Module 4](M5.png)

### Module 5: Emergency Dispatch (Dijkstra & Road Closure)
![Module 5](M6.png)

### Module 6: Fire Station Planner (Floyd-Warshall)
![Module 6](M7.png)

## Time Complexity Analysis
| Module / Algorithm | Time Complexity |
| :--- | :--- |
| Hash Table Search / Insert | $O(1)$ average, $O(V)$ worst case |
| BFS & DFS Traversal | $O(V + E)$ |
| Kruskal's MST (Disjoint Set) | $O(E \log E)$ |
| Prim's MST (Custom Min-Heap) | $O((V + E) \log V)$ |
| Dijkstra's Shortest Path | $O((V + E) \log V)$ |
| Floyd-Warshall All-Pairs Shortest Path | $O(V^3)$ |
