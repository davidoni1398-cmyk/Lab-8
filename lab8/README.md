# Lab 8 — Graph Representation and BFS Traversal

COSC 214 — Data Structures and Algorithms  
David Oni

## Part 1 — Graph Representation

### 1.1 Edge list

| Edge | Endpoints |
|---|---|
| a | U–V |
| b | V–Z |
| c | V–V |
| d | Z–W |
| e | Z–X |
| f | W–X |
| g | U–W |
| h | W–Y |
| j | U–Y |

There are 6 vertices and 9 edges, including the self-loop c at V.

### 1.2 Adjacency list

| Node | Neighbors (in insertion order) | Degree |
|---|---|---:|
| U | V, W, Y | 3 |
| V | U, Z, V, V | 4 |
| W | Z, X, U, Y | 4 |
| X | Z, W | 2 |
| Y | W, U | 2 |
| Z | V, W, X | 3 |

An undirected self-loop contributes two to the degree. The sum of degrees is 18, which is twice the number of edges.

**Reflection 1.2:** The space complexity is O(V + E) because the map has one entry per vertex and the lists contain two entries per undirected edge. Both directions are stored so each endpoint can find the other as a neighbor.

Java implementation: `GraphRepresentation.buildGraphUVWXYZ()` and `printAdjList()`.

### 1.3 Adjacency matrix

The diagram includes a loop at V, although the matrix instructions say to use zero diagonal entries. The following binary matrix represents the actual drawing faithfully, with a 1 at V,V. If the zero-diagonal instruction takes precedence, change that single cell to 0 (and omit edge c and its two list entries for a consistent loop-free graph).

| | U (0) | V (1) | W (2) | X (3) | Y (4) | Z (5) |
|---|---:|---:|---:|---:|---:|---:|
| U | 0 | 1 | 1 | 0 | 1 | 0 |
| V | 1 | 1 | 0 | 0 | 0 | 1 |
| W | 1 | 0 | 0 | 1 | 1 | 1 |
| X | 0 | 0 | 1 | 0 | 0 | 1 |
| Y | 1 | 0 | 1 | 0 | 0 | 0 |
| Z | 0 | 1 | 1 | 1 | 0 | 0 |

**Reflection 1.3:** The matrix has 6 × 6 = 36 cells. There are 17 nonzero cells because eight ordinary edges use two cells each and the self-loop uses one cell. Under the zero-diagonal convention there are 16 nonzero cells. An adjacency list is usually better for sparse graphs because a matrix reserves space even for nonexistent edges.

Java implementation: `GraphRepresentation.buildMatrix()` and `printMatrix()`. The main method prints both matrix variants.

### 1.4 List versus matrix

| Operation | Adjacency list | Adjacency matrix |
|---|---|---|
| Space | O(V + E) | O(V²) |
| Is there an edge between u and v? | O(deg(u)), worst-case O(V) for a simple graph | O(1) |
| List all neighbors of u | O(deg(u)) | O(V) |
| Full traversal | O(V + E) | O(V²) |

**Reflection 1.4:** Checking one edge costs O(deg(u)) on the list and O(1) on the matrix; listing a vertex's neighbors costs O(deg(u)) on the list and O(V) on the matrix. I would choose an adjacency list for a sparse graph because it stores existing edges rather than every possible connection. Hash map lookup is assumed to take expected constant time.

### 1.5 Integer adjacency list

Edges: (0,1), (0,2), (1,3), (2,3), (4,5).

| Node | Neighbors | Degree |
|---|---|---:|
| 0 | 1, 2 | 2 |
| 1 | 0, 3 | 2 |
| 2 | 0, 3 | 2 |
| 3 | 1, 2 | 2 |
| 4 | 5 | 1 |
| 5 | 4 | 1 |

Implementation approach: create a map, create a list for each endpoint if necessary, and add both directions. `buildGraph()` uses `computeIfAbsent` to preserve existing lists. An edge-only builder cannot infer isolated vertices that never appear in the input.

**Knowledge check**

1. `putIfAbsent` initializes a missing key without replacing an existing list. Using `put` repeatedly could erase neighbors already added.
2. Calling `.add()` on the null result of `graph.get(node)` throws a `NullPointerException`.
3. `getOrDefault` returns a default list for a missing key but does not insert it into the map. Adding to that temporary list would not save the neighbor in the graph.

## Part 2 — BFS Traversal

### 2.1 BFS concept

BFS uses a first-in, first-out queue to process vertices in increasing distance from the starting vertex. All vertices at distance k are processed before vertices at distance k+1.

### 2.2 Prediction exercise

1. From node 1: 1, 2, 3, 4.
2. Degrees: node 1 = 1, node 2 = 3, node 3 = 1, node 4 = 1. Node 2 has the highest degree.
3. From node 3: 3, 2, 1, 4. The order changes because BFS starts at a different vertex and distances are measured from that vertex. Ties follow the neighbor insertion order.

### 2.3 Trace exercise

BFS from node 1:

| Step | Dequeue | Neighbors enqueued | Queue after step |
|---|---|---|---|
| Init | — | — | [1] |
| 1 | 1 | 2 | [2] |
| 2 | 2 | 3, 4 | [3, 4] |
| 3 | 3 | None | [4] |
| 4 | 4 | None | [] |

Traversal: **1, 2, 3, 4**.

BFS from node 0 on the Section 1.5 graph:

| Step | Dequeue | Neighbors enqueued | Queue after step |
|---|---|---|---|
| Init | — | — | [0] |
| 1 | 0 | 1, 2 | [1, 2] |
| 2 | 1 | 3 | [2, 3] |
| 3 | 2 | None | [3] |
| 4 | 3 | None | [] |

Traversal: **0, 1, 2, 3**. Nodes 4 and 5 are never visited because they belong to a disconnected component. Node 3 is enqueued only once because it is marked when discovered from node 1.

### 2.4 BFS skeleton

The completed method is `BFSTraversal.bfs()`. It checks the start vertex, creates a visited set and queue, marks and enqueues the start, polls the queue, and adds only newly discovered neighbors. `visited.add(neighbor)` returns true when the neighbor is newly added.

### 2.5 Debugging exercise

**Bug 1:** Without a visited set, vertices are repeatedly enqueued around cycles and even across ordinary undirected edges in both directions. The traversal may never terminate and may exhaust memory.

**Bug 2:** `graph.get(current)` returns null if the key is missing. Iterating over that null result causes a `NullPointerException`, for example when the start vertex does not exist.

Corrected version (same algorithm as `BFSTraversal.bfs()`):

```java
if (!graph.containsKey(start)) return;
Set<Integer> visited = new HashSet<>();
Queue<Integer> queue = new LinkedList<>();
visited.add(start);
queue.add(start);
while (!queue.isEmpty()) {
    int current = queue.poll();
    System.out.print(current + " ");
    for (int neighbor : graph.getOrDefault(current, Collections.emptyList())) {
        if (visited.add(neighbor)) queue.add(neighbor);
    }
}
```

### 2.6 BFS on an adjacency matrix

| Representation | How BFS finds neighbors | Total BFS time (worst case) |
|---|---|---|
| Adjacency list | Iterate over the current vertex's neighbor list | O(V + E) |
| Adjacency matrix | Scan every column in the current vertex's row and test for 1 | O(V²) |

Replacement loop:

```java
for (int neighbor = 0; neighbor < matrix.length; neighbor++) {
    if (matrix[current][neighbor] == 1 && !visited[neighbor]) {
        visited[neighbor] = true;
        queue.add(neighbor);
    }
}
```

The complete implementation is `BFSTraversal.bfsMatrix()`. It scans V entries per processed vertex, regardless of how many neighbors exist.

### 2.7 Complexity and reflection

| Metric | Value | Explanation |
|---|---|---|
| Time | O(V + E) | Each reachable vertex is processed once and each undirected edge in its component is examined twice at most. |
| Auxiliary space | O(V) | The visited set and queue each hold at most V vertices. This excludes the input graph. |

**Reflection 2.7:** Marking a vertex when enqueuing prevents multiple parents from adding the same vertex. If marking happens on dequeue, node 3 in the second trace can be enqueued by both 1 and 2 before it is processed. This wastes memory and work and can cause duplicate output unless additional checks are used.

## Coding quiz

### Question 1 — Adjacency matrix

`CodingQuiz.buildMatrix(edges, n)` allocates a square matrix and sets both symmetric cells for each edge. `degree(matrix, node)` counts the 1s in the selected row, as requested for the loop-free binary matrix in the quiz. A self-loop would need an additional contribution for conventional undirected degree.

The example returns degree 3 for node 2. Degree takes O(V) time because all V cells in one row must be inspected, and O(1) extra space.

### Question 2 — Adjacency list

`CodingQuiz.matrixToList(matrix)` creates a list for every row, including empty rows. It scans columns in increasing order, so each neighbor list is sorted without an additional sorting step.

Expected result: `{0=[1, 2], 1=[0, 2], 2=[0, 1, 3], 3=[2]}`.

The runtime is O(V²). Every matrix cell must be inspected in the general case because an unexamined cell could contain an edge. The result uses O(V + E) space for a simple undirected graph, and the method uses O(1) additional working space excluding its output.

## Complexity analysis of Java methods

V = vertices, E = edges. Generalized bounds are given even for the fixed six-vertex example. Hash operations are expected constant time; list appends are amortized constant time. Input and output storage are distinguished from working memory.

| Method | Time | Space including output / auxiliary |
|---|---|---|
| buildGraphUVWXYZ | O(V + E) | O(V + E) result; O(1) extra |
| printAdjList | O(V log V + E) | O(V) extra for sorted keys and at most O(V) temporary line text for this simple graph with one loop |
| GraphRepresentation.buildMatrix | O(V² + E) | O(V²) result; O(1) extra |
| printMatrix | O(V²) | O(V) temporary header string |
| buildGraph | O(V + E) | O(V + E) result; O(1) extra |
| bfs / correctedBfs | O(V + E) | O(V) auxiliary |
| bfsMatrix | O(V²) | O(V) auxiliary |
| CodingQuiz.buildMatrix | O(V² + E) | O(V²) result; O(1) extra |
| degree | O(V) | O(1) auxiliary |
| matrixToList | O(V²) | O(V + E) result; O(1) extra |

## Compile and run

From the lab8 directory:

```bash
javac GraphRepresentation.java BFSTraversal.java CodingQuiz.java
java GraphRepresentation
java BFSTraversal
java CodingQuiz
```

The main methods demonstrate the graph representations, all requested BFS starting points, and the coding quiz examples including an isolated vertex.
