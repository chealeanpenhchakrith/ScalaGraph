# Functional Graphs in Scala 3 & ZIO 2

A pure functional graph data structure library and interactive CLI application built with Scala 3, SBT, and ZIO 2. The project demonstrates advanced functional programming paradigms including immutable data structures, tail-recursive graph algorithms, implicit extensions, JSON serialization, and effectful terminal-based interfaces.

---

## Project Overview

This project is structured as a multi-project SBT build composed of two main components:

1. **`core` (Pure Functional Core Library)**
   - **Graph Structures**: Generic representation of graphs parameterized by vertex type `[V]`. It includes concrete implementations for both **Directed Graphs (Digraphs)** and **Undirected Graphs** with weighted edges.
   - **Graph Operations**: Graph traversal and optimization algorithms including Depth-First Search (DFS), Breadth-First Search (BFS), Cycle Detection, and Dijkstra's Shortest Path algorithm.
   - **JSON Serialization**: Encoders and decoders using `zio-json` to serialize and deserialize graph representations.
   - **GraphViz DOT Export**: Visual representation utility using Scala 3 extension methods.

2. **`app` (Interactive CLI Application)**
   - An interactive terminal application built on ZIO 2.
   - Simulates a European railway network where vertices are cities and edge weights represent travel durations in hours.
   - Integrates the `core` library using a ZIO `Ref` for functional state management.

---

## Project Structure

```text
Scala-Project/
├── build.sbt                 # Multi-project build configuration
├── project/
│   └── build.properties      # SBT version properties
├── core/                     # Core graph library
│   └── src/
│       ├── main/scala/graphs/
│       │   ├── Graph.scala                 # Graph trait & Edge case class
│       │   ├── DirectedGraph.scala         # Directed graph implementation
│       │   ├── UndirectedGraph.scala       # Undirected graph implementation
│       │   ├── GraphOperations.scala       # Tail-recursive algorithms
│       │   └── GraphVizExtensions.scala    # DOT format export extensions
│       └── test/scala/
│           ├── DirectedGraphSpec.scala     # Directed graph & JSON tests
│           ├── UndirectedGraphSpec.scala   # Undirected graph & JSON tests
│           ├── GraphOperationsSpec.scala   # DFS, BFS, cycle, Dijkstra tests
│           └── GraphVizSpec.scala          # DOT export tests
└── app/                      # ZIO 2 interactive CLI app
    └── src/
        └── main/scala/app/
            └── GraphConsoleApp.scala       # Application main runner & terminal UI
```

---

## Design Decisions

### 1. Parametric Polymorphism `[V]`
The graph interface (`Graph[V]`) and edge definition (`Edge[V]`) are parameterized by vertex type `[V]`. This allows developers to use any node identifier type (e.g., `String`, `Int`, or custom domain-specific case classes) without modifying the library code.

### 2. Functional Purity & Immutability
All core graph components are fully immutable. Operations such as `addEdge` and `removeEdge` return a *new* graph instance instead of mutating the current instance:
```scala
def addEdge(from: V, to: V, weight: Double): Graph[V]
def removeEdge(from: V, to: V): Graph[V]
```
This guarantees thread safety, referential transparency, and prevents side effects.

### 3. Decoupled Operations Architecture
The graph traversal algorithms in `GraphOperations` are completely decoupled from the concrete `Graph` classes. Rather than taking a `Graph` instance as input, they accept neighbor lookup functions:
```scala
def dfs[V](start: V)(neighbors: V => Set[V]): List[V]
def dijkstra[V](start: V)(neighbors: V => Set[(V, Double)]): Map[V, Double]
```
* **Rationale**: This separates structural representation from algorithm logic, fulfilling the Single Responsibility Principle. The algorithms can run on any structure that can supply a neighbor function, facilitating modular testing and high reusability.

### 4. Tail-Recursive Graph Algorithms (`@tailrec`)
To prevent stack overflow errors when running traversals on massive graphs, all graph algorithms are written with tail-recursive helper loops annotated with `@tailrec`:
- `dfs` accumulates the traversal order in a list and processes nodes via a stack-like structure.
- `bfs` processes nodes using a functional `Queue`.
- `hasCycle` maintains a tracking state of `visiting` and `visited` sets to detect back-edges.
- `dijkstra` tracks unvisited nodes using a priority list and updates shortest distances recursively.

### 5. Type Safe Extensions
Export to GraphViz DOT format is implemented as a Scala 3 extension method in `GraphVizExtensions`. It adds `.toDOT` dynamically to any `Graph[V]` instance without polluting the base trait's API definition.

### 6. ZIO 2 Application State Management
In `GraphConsoleApp`, state needs to be updated dynamically when the user adds or removes a railway track. To handle this functionally without using mutable `var` fields, the application wraps the graph state in a ZIO `Ref`:
```scala
graphRef <- Ref.make(initialGraph)
...
_ <- graphRef.update(_.addEdge(from, to, weight))
```
This ensures safe, concurrent, and functional state updates.

---

## Instructions

### Prerequisites
- [Java JDK 17 or higher](https://adoptium.net/) (Java 26 supported)
- [SBT (Simple Build Tool)](https://www.scala-sbt.org/)

### Build the Project
Compile the core library and terminal application:
```bash
sbt compile
```

### Run the Tests
Execute the ScalaTest suite across the codebase:
```bash
sbt test
```

### Run the Application
Launch the interactive ZIO 2 CLI application:
```bash
sbt app/run
```

---

## Usage Examples

### 1. Library Usage (Programmatic)

You can construct graphs, perform operations, serialize them to JSON, or export to GraphViz DOT programmatically:

```scala
import graphs.*
import graphs.GraphOperations.*
import graphs.GraphVizExtensions.*
import zio.json.*

// 1. Create a Directed Graph
val routeMap = DirectedGraph.empty[String]
  .addEdge("Paris", "Lyon", 2.0)
  .addEdge("Lyon", "Geneve", 2.0)
  .addEdge("Paris", "Lille", 1.0)

// 2. Perform a DFS traversal
val dfsOrder = dfs("Paris")(v => routeMap.neighbors(v).map(_.to))
println(s"DFS Order: ${dfsOrder.mkString(" -> ")}") // Paris -> Lille -> Lyon -> Geneve

// 3. Compute Shortest Path with Dijkstra
val shortestTimes = dijkstra("Paris")(v => routeMap.neighbors(v).map(e => e.to -> e.weight))
println(s"Shortest travel time to Geneve: ${shortestTimes.getOrElse("Geneve", Double.PositiveInfinity)} hours") // 4.0 h

// 4. Serialize Graph to JSON
val jsonString = routeMap.toJson
println(jsonString)

// 5. Convert Graph to GraphViz DOT Format
val dotRepresentation = routeMap.toDOT
println(dotRepresentation)
```

### 2. Interactive Console Application (CLI)

When running `sbt app/run`, you will interact with the following CLI menu:

```text
Functional Graphs - application ZIO
Scénario: réseau ferroviaire européen orienté
Les poids représentent des durées approximatives en heures.


1. Afficher les villes
2. Afficher les trajets
3. Afficher les voisins d'une ville
4. Parcours DFS depuis une ville
5. Parcours BFS depuis une ville
6. Détecter un cycle
7. Plus courts chemins avec Dijkstra
8. Ajouter un trajet
9. Supprimer un trajet
10. Exporter en GraphViz DOT
0. Quitter
Choix: 
```

Example interactions:
- **Option 1 (Afficher les villes)**: Lists all active railway stations (e.g., Paris, Lyon, Lille, etc.).
- **Option 7 (Plus courts chemins avec Dijkstra)**: Enter `Paris` to see travel times to all reachable cities.
- **Option 10 (Exporter en GraphViz DOT)**: Outputs the DOT representation of the current railway network, which can be visualized online (e.g., on [Edotor](https://edotor.net/) or [Graphviz Online](https://dreampuf.github.io/GraphvizOnline/)).

---

## Testing

The project uses [ScalaTest](https://www.scalatest.org/) with the `FlatSpec` style and `Matchers` assertions to verify correctness.

### Test Suites Included
- **[DirectedGraphSpec](file:///Users/rithchea/Desktop/Vie/Efrei/Scala-Project/core/src/test/scala/DirectedGraphSpec.scala)**:
  - Empty digraph initial behavior.
  - Adding and removing directed edges (correctness of single-direction neighbors).
  - JSON serialization and deserialization validation using `zio-json`.
- **[UndirectedGraphSpec](file:///Users/rithchea/Desktop/Vie/Efrei/Scala-Project/core/src/test/scala/UndirectedGraphSpec.scala)**:
  - Bidirectional edge creation on adding an edge.
  - Bidirectional edge deletion on removing an edge.
  - JSON serialization and deserialization validation.
- **[GraphOperationsSpec](file:///Users/rithchea/Desktop/Vie/Efrei/Scala-Project/core/src/test/scala/GraphOperationsSpec.scala)**:
  - DFS and BFS traversals (verifying levels, order, cycle-safety, and uniqueness).
  - Cycle detection logic validation (verifying true/false for cyclic, acyclic, and disconnected graphs).
  - Dijkstra shortest path validation (verifying path weighting, indirect paths preference, unreachable nodes, and negative edge weight rejection).
- **[GraphVizSpec](file:///Users/rithchea/Desktop/Vie/Efrei/Scala-Project/core/src/test/scala/GraphVizSpec.scala)**:
  - Correct formatting of directed graphs (`digraph`, `->`).
  - Correct formatting and deduplication of undirected graphs (`graph`, `--`).

### Running Tests
To run all tests:
```bash
sbt test
```
To run tests only for the core module:
```bash
sbt core/test
```
