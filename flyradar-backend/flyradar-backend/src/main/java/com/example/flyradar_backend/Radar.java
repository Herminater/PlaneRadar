package com.example.flyradar_backend;
import java.util.ArrayList;
import java.lang.Math;
import java.util.Arrays;
import java.util.Collections;

public class Radar {
    private int numOfPlanes = 10;
    private ArrayList<Plane> plane_list;
    private Integer[][] edges = new Integer[numOfPlanes][numOfPlanes];


    public Radar(){
        plane_list = new ArrayList<Plane>();
        System.out.println("Initializing Radar");
        for (int i=0; i<numOfPlanes; i++){
            plane_list.add(new Plane(i)); // vi laver 10 fly
        }
        updatePlaneEdges();;
    }

    public ArrayList<Plane> get_plane_pos(){
        System.out.println("Returning plane positions");
        return plane_list;
    }

    public void updatePlanePos(){ // vi flytter hvert fly i en tilfældig retning
        for (Plane p : plane_list){
            p.randomMove();;
        }
    }

    public void updatePlaneEdges(){
        System.out.println("Opdaterer edges");
        for (int i=0; i<numOfPlanes; i++){
            for (int j=i+1; j<numOfPlanes; j++){
                int dist = getDist(plane_list.get(i), plane_list.get(j)); // dist er taget ved hjælp af koordinaterne af flyene
                edges[i][j] = dist;     // bidirectional
                edges[j][i] = dist;
            }
        }
    }
    public Integer getNumOfPlanes(){
        return numOfPlanes;
    }

    public ArrayList<Plane> getPlaneList(){
        return plane_list;
    }

    public Integer[][] getEdges(){
        return edges;
    }

    public Plane getPlane(Integer index){
        return plane_list.get(index);
    }
    public int getDist(Plane a, Plane b){
        return (int) Math.round(Math.sqrt((Math.abs(a.getPosX() - b.getPosX()) + Math.abs(a.getPosY() - b.getPosY()))));
    }

    public Integer[] dijkstra(int source, int banA, int banB) { // flyene har egne id, som er samme som index i plane_list
    int n = edges.length;
    final int INF = Integer.MAX_VALUE;

    Integer[] dist = new Integer[n];
    Integer[] prev = new Integer[n];
    boolean[] visited = new boolean[n];

    Arrays.fill(dist, INF);
    Arrays.fill(prev, -1);
    dist[source] = 0;

    for (int round = 0; round < n; round++) {
        int u = -1;
        for (int i = 0; i < n; i++) {
            if (!visited[i] && (u == -1 || dist[i] < dist[u])) { // vi går igennem alle edges og finder den der har kortest dist
                u = i;                                           // det vil da være den vi går til næste gang
            }
        }

        if (u == -1 || dist[u] == INF) break; // vi har visited alle eller en disconnected graf
        visited[u] = true;

        for (int v = 0; v < n; v++) {
            if (v == u || visited[v]) continue;   // vi springer allerede behandlede noder over

            // Skip the direct edge between banA and banB (both directions)
            if ((u == banA && v == banB) || (u == banB && v == banA)) continue;

            int newDist = dist[u] + edges[u][v]; // vi opdaterer edges fra den vi besøger
            if (newDist < dist[v]) {
                dist[v] = newDist;
                prev[v] = u;
            }
        }
    }
    return prev; // dette er en list af korteste veje til alle noder fra a
}

   public ArrayList<Plane> getShortestPath(int a, int b) {
        Integer[] prev = dijkstra(a, a, b);
        ArrayList<Plane> shortestPath = new ArrayList<>();

        for (int node = b; node != -1; node = prev[node]) {
            shortestPath.add(getPlane(node));
        }
        Collections.reverse(shortestPath);

        // If the first node isn't the source, b was unreachable
        if (shortestPath.isEmpty() || !shortestPath.get(0).equals(getPlane(a))) {
            return new ArrayList<>();
        }
    return shortestPath;
}
}
