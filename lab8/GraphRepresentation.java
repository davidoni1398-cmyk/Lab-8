import java.util.*;

public class GraphRepresentation {
    static final String[] NODES = {"U", "V", "W", "X", "Y", "Z"};
    static final int[][] EDGES = {{0,1},{1,5},{1,1},{5,2},{5,3},{2,3},{0,2},{2,4},{0,4}};

    public static Map<String, List<String>> buildGraphUVWXYZ() {
        Map<String, List<String>> graph = new HashMap<>();
        for (String node : NODES) graph.put(node, new ArrayList<>());
        for (int[] edge : EDGES) {
            String u = NODES[edge[0]], v = NODES[edge[1]];
            graph.get(u).add(v);
            graph.get(v).add(u);
        }
        return graph;
    }

    public static void printAdjList(Map<String, List<String>> graph) {
        for (String node : new TreeSet<>(graph.keySet()))
            System.out.println(node + " -> " + graph.get(node));
    }

    public static int[][] buildMatrix() {
        int[][] matrix = new int[NODES.length][NODES.length];
        for (int[] edge : EDGES) {
            int u = edge[0], v = edge[1];
            matrix[u][v] = 1;
            matrix[v][u] = 1;
        }
        return matrix;
    }

    public static void printMatrix(int[][] matrix) {
        System.out.println("  " + String.join(" ", NODES));
        for (int i = 0; i < matrix.length; i++) {
            System.out.print(NODES[i] + " ");
            for (int value : matrix[i]) System.out.print(value + " ");
            System.out.println();
        }
    }

    public static Map<Integer, List<Integer>> buildGraph(int[][] edges) {
        Map<Integer, List<Integer>> graph = new HashMap<>();
        for (int[] edge : edges) {
            int u = edge[0], v = edge[1];
            graph.computeIfAbsent(u, key -> new ArrayList<>()).add(v);
            graph.computeIfAbsent(v, key -> new ArrayList<>()).add(u);
        }
        return graph;
    }

    public static void main(String[] args) {
        printAdjList(buildGraphUVWXYZ());
        System.out.println("Matrix including the self-loop:");
        printMatrix(buildMatrix());
        int[][] noLoop = buildMatrix();
        noLoop[1][1] = 0;
        System.out.println("Matrix following the zero-diagonal instruction:");
        printMatrix(noLoop);
        int[][] edges = {{0,1},{0,2},{1,3},{2,3},{4,5}};
        System.out.println(new TreeMap<>(buildGraph(edges)));
    }
}
