import java.util.*;

public class CodingQuiz {
    public static int[][] buildMatrix(int[][] edges, int n) {
        int[][] matrix = new int[n][n];
        for (int[] edge : edges) {
            int a = edge[0], b = edge[1];
            matrix[a][b] = matrix[b][a] = 1;
        }
        return matrix;
    }

    public static int degree(int[][] matrix, int node) {
        int count = 0;
        for (int value : matrix[node]) {
            if (value == 1) count++;
        }
        return count;
    }

    public static Map<Integer, List<Integer>> matrixToList(int[][] matrix) {
        Map<Integer, List<Integer>> graph = new LinkedHashMap<>();
        for (int i = 0; i < matrix.length; i++) {
            List<Integer> neighbors = new ArrayList<>();
            for (int j = 0; j < matrix[i].length; j++) {
                if (matrix[i][j] == 1) neighbors.add(j);
            }
            graph.put(i, neighbors);
        }
        return graph;
    }

    public static void main(String[] args) {
        int[][] matrix = buildMatrix(new int[][]{{0,1},{0,2},{1,2},{2,3}}, 4);
        System.out.println("Degree of 2: " + degree(matrix, 2));
        System.out.println(matrixToList(matrix));
        System.out.println("Isolated vertex test: " + matrixToList(buildMatrix(new int[][]{{0,1}}, 3)));
    }
}
