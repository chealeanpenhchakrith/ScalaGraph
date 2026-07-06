# Part 2 Implementation Plan: Graph Operations

This document describes how to implement the second part of the project from
`INSTRUCTIONS.md`: DFS, BFS, cycle detection, and Dijkstra's algorithm.

## Goal

Implement graph algorithms independently from the `Graph[V]` trait created in
part 1.

The algorithms should not depend directly on `DirectedGraph`, `UndirectedGraph`,
or `Edge`. Instead, each algorithm should receive a function that provides the
neighbors of a vertex.

Recommended structure:

```scala
package graphs

object GraphOperations {
  def dfs[V](start: V)(neighbors: V => Set[V]): List[V] = ???

  def bfs[V](start: V)(neighbors: V => Set[V]): List[V] = ???

  def hasCycle[V](vertices: Set[V])(neighbors: V => Set[V]): Boolean = ???

  def dijkstra[V](start: V)(neighbors: V => Set[(V, Double)]): Map[V, Double] = ???
}
```

This design keeps the algorithms reusable with different graph representations,
including simple `Map[V, Set[V]]` test graphs.

## Step 1: Add GraphOperations

Create:

```text
core/src/main/scala/graphs/GraphOperations.scala
```

Add an object:

```scala
object GraphOperations
```

All four algorithms should be placed inside this object.

Use immutable collections and tail-recursive helper functions where possible.

## Step 2: Implement DFS

Signature:

```scala
def dfs[V](start: V)(neighbors: V => Set[V]): List[V]
```

Purpose:

Traverse all vertices reachable from `start` using depth-first search.

Internal state:

- `visited: Set[V]`
- `stack: List[V]`
- `order: List[V]`

Algorithm:

1. Start with `stack = List(start)`.
2. If the stack is empty, return the traversal order.
3. Take the first vertex from the stack.
4. If it has already been visited, skip it.
5. Otherwise:
   - add it to `visited`
   - add it to `order`
   - push its unvisited neighbors onto the stack
6. Repeat with a tail-recursive helper.

Important:

Use `@tailrec` from `scala.annotation.tailrec`.

## Step 3: Implement BFS

Signature:

```scala
def bfs[V](start: V)(neighbors: V => Set[V]): List[V]
```

Purpose:

Traverse all vertices reachable from `start` level by level.

Internal state:

- `visited: Set[V]`
- `queue: scala.collection.immutable.Queue[V]`
- `order: List[V]`

Algorithm:

1. Start with a queue containing only `start`.
2. If the queue is empty, return the traversal order.
3. Dequeue the next vertex.
4. If it has already been visited, skip it.
5. Otherwise:
   - add it to `visited`
   - add it to `order`
   - enqueue its unvisited neighbors at the end of the queue
6. Repeat with a tail-recursive helper.

## Step 4: Implement Cycle Detection

Signature:

```scala
def hasCycle[V](vertices: Set[V])(neighbors: V => Set[V]): Boolean
```

Recommended first version:

Implement directed graph cycle detection.

Purpose:

Detect whether any vertex in the graph is part of a directed cycle.

Internal state:

- `visited: Set[V]`: vertices that have already been fully checked
- `visiting: Set[V]`: vertices currently in the active DFS path

Algorithm:

1. Iterate through all vertices.
2. Start DFS from every vertex that has not already been fully checked.
3. During DFS:
   - if the current vertex is already in `visiting`, a cycle exists
   - if the current vertex is already in `visited`, skip it
   - otherwise, add it to `visiting` and check its neighbors
4. When all neighbors are checked, move the vertex from `visiting` to `visited`.

Note:

This detects directed cycles. For undirected cycle detection, a separate version
would need to track the parent vertex to avoid treating the reverse edge as a
cycle.

## Step 5: Implement Dijkstra

Signature:

```scala
def dijkstra[V](start: V)(neighbors: V => Set[(V, Double)]): Map[V, Double]
```

Purpose:

Compute the shortest distance from `start` to every reachable vertex in a graph
with non-negative edge weights.

Internal state:

- `distances: Map[V, Double]`
- `visited: Set[V]`
- priority queue containing `(vertex, distance)`

Algorithm:

1. Start with `distances = Map(start -> 0.0)`.
2. Add `(start, 0.0)` to the priority queue.
3. Take the vertex with the smallest distance.
4. If the vertex was already visited, skip it.
5. Otherwise, inspect each weighted neighbor `(next, weight)`.
6. Compute `newDistance = currentDistance + weight`.
7. If `newDistance` is smaller than the existing distance for `next`, update
   `distances` and enqueue `(next, newDistance)`.
8. Continue until the queue is empty.
9. Return `distances`.

Important:

Scala's default `PriorityQueue` returns the largest element first. Reverse the
ordering so the smallest distance is processed first.

Dijkstra assumes all weights are non-negative. Tests should use only
non-negative weights.

## Step 6: Add Tests

Create:

```text
core/src/test/scala/GraphOperationsSpec.scala
```

Recommended test cases:

### DFS

- Traverses a simple connected graph.
- Traverses a graph with branches.
- Does not loop forever when the graph contains a cycle.

### BFS

- Visits vertices level by level.
- Does not visit the same vertex twice.
- Handles cycles safely.

### Cycle Detection

- Returns `false` for a directed acyclic graph.
- Returns `true` for a directed graph with a cycle.
- Detects a cycle in a disconnected graph component.

### Dijkstra

- Computes shortest paths from the start vertex.
- Chooses a shorter indirect path instead of a longer direct path.
- Does not include unreachable vertices in the result.

## Step 7: Adapt Existing Graphs When Needed

The algorithms should remain independent, but they can still be used with the
part 1 graph types through small adapter functions.

For unweighted algorithms:

```scala
val simpleNeighbors: String => Set[String] =
  vertex => graph.neighbors(vertex).map(_.to)
```

For Dijkstra:

```scala
val weightedNeighbors: String => Set[(String, Double)] =
  vertex => graph.neighbors(vertex).map(edge => (edge.to, edge.weight))
```

This keeps part 2 reusable while still compatible with the graph data structures
from part 1.

## Recommended Implementation Order

1. Create `GraphOperations.scala`.
2. Implement `dfs`.
3. Add DFS tests.
4. Implement `bfs`.
5. Add BFS tests.
6. Implement directed `hasCycle`.
7. Add cycle detection tests.
8. Implement `dijkstra`.
9. Add Dijkstra tests.
10. Run `sbt test`.

Expected result:

```text
All tests passed.
```
