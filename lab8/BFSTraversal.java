import java.util.*;

public class BFSTraversal {
    public static void bfs(Map<Integer, List<Integer>> graph, int start) {
        if (!graph.containsKey(start)) return;
        Set<Integer> visited = new HashSet<>();
        Queue<Integer> queue = new LinkedList<>();
        visited.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            int current = queue.poll();
            System.out.print(current + " ");
            for (int neighbor : graph.getOrDefault(current, Collections.emptyList())) {
                // add returns true only if the neighbor was not already visited.
                if (visited.add(neighbor)) queue.add(neighbor);
            }
        }
    }

    // Corrected debugging exercise; reuse the safe BFS implementation.
    public static void correctedBfs(Map<Integer, List<Integer>> graph, int start) {
        bfs(graph, start);
    }

    public static void bfsMatrix(int[][] matrix, int start) {
        if (start < 0 || start >= matrix.length) return;
        boolean[] visited = new boolean[matrix.length];
        Queue<Integer> queue = new LinkedList<>();
        visited[start] = true;
        queue.add(start);
        while (!queue.isEmpty()) {
            int current = queue.poll();
            System.out.print(current + " ");
            for (int neighbor = 0; neighbor < matrix.length; neighbor++) {
                if (matrix[current][neighbor] == 1 && !visited[neighbor]) {
                    visited[neighbor] = true;
                    queue.add(neighbor);
                }
            }
        }
    }

    public static void main(String[] args) {
        Map<Integer, List<Integer>> first = GraphRepresentation.buildGraph(new int[][]{{1,2},{2,3},{2,4}});
        System.out.print("BFS from 1: "); bfs(first, 1); System.out.println();
        System.out.print("BFS from 3: "); bfs(first, 3); System.out.println();
        Map<Integer, List<Integer>> second = GraphRepresentation.buildGraph(new int[][]{{0,1},{0,2},{1,3},{2,3},{4,5}});
        System.out.print("BFS from 0: "); correctedBfs(second, 0); System.out.println();
        System.out.print("Matrix BFS from U (index 0): "); bfsMatrix(GraphRepresentation.buildMatrix(), 0); System.out.println();
    }
}
