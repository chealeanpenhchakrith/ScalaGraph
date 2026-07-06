package graphs

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class GraphOperationsSpec extends AnyFlatSpec with Matchers {

  "GraphOperations.dfs" should "traverse a simple connected graph" in {
    val graph = Map(
      "A" -> Set("B"),
      "B" -> Set("C"),
      "C" -> Set.empty[String]
    )

    val result = GraphOperations.dfs("A")(vertex => graph.getOrElse(vertex, Set.empty))

    result shouldBe List("A", "B", "C")
  }

  it should "traverse a graph with branches depth-first" in {
    val graph = Map(
      "A" -> Set("B", "C"),
      "B" -> Set("D"),
      "C" -> Set.empty[String],
      "D" -> Set.empty[String]
    )

    val result = GraphOperations.dfs("A")(vertex => graph.getOrElse(vertex, Set.empty))

    result.head shouldBe "A"
    result.toSet shouldBe Set("A", "B", "C", "D")
    result should have size 4
  }

  it should "not loop forever when the graph contains a cycle" in {
    val graph = Map(
      "A" -> Set("B"),
      "B" -> Set("C"),
      "C" -> Set("A")
    )

    val result = GraphOperations.dfs("A")(vertex => graph.getOrElse(vertex, Set.empty))

    result.toSet shouldBe Set("A", "B", "C")
    result should have size 3
  }

  "GraphOperations.bfs" should "traverse vertices level by level" in {
    val graph = Map(
      "A" -> Set("B"),
      "B" -> Set("C"),
      "C" -> Set.empty[String]
    )

    val result = GraphOperations.bfs("A")(vertex => graph.getOrElse(vertex, Set.empty))

    result shouldBe List("A", "B", "C")
  }

  it should "visit each reachable vertex only once" in {
    val graph = Map(
      "A" -> Set("B", "C"),
      "B" -> Set("D"),
      "C" -> Set("D"),
      "D" -> Set.empty[String]
    )

    val result = GraphOperations.bfs("A")(vertex => graph.getOrElse(vertex, Set.empty))

    result.head shouldBe "A"
    result.toSet shouldBe Set("A", "B", "C", "D")
    result should have size 4
  }

  it should "not loop forever when the graph contains a cycle" in {
    val graph = Map(
      "A" -> Set("B"),
      "B" -> Set("C"),
      "C" -> Set("A")
    )

    val result = GraphOperations.bfs("A")(vertex => graph.getOrElse(vertex, Set.empty))

    result.toSet shouldBe Set("A", "B", "C")
    result should have size 3
  }

  "GraphOperations.hasCycle" should "return false for a directed acyclic graph" in {
    val graph = Map(
      "A" -> Set("B", "C"),
      "B" -> Set("D"),
      "C" -> Set.empty[String],
      "D" -> Set.empty[String]
    )

    val result = GraphOperations.hasCycle(graph.keySet)(vertex => graph.getOrElse(vertex, Set.empty))

    result shouldBe false
  }

  it should "return true for a directed graph with a cycle" in {
    val graph = Map(
      "A" -> Set("B"),
      "B" -> Set("C"),
      "C" -> Set("A")
    )

    val result = GraphOperations.hasCycle(graph.keySet)(vertex => graph.getOrElse(vertex, Set.empty))

    result shouldBe true
  }

  it should "detect a cycle in a disconnected graph component" in {
    val graph = Map(
      "A" -> Set("B"),
      "B" -> Set.empty[String],
      "C" -> Set("D"),
      "D" -> Set("C")
    )

    val result = GraphOperations.hasCycle(graph.keySet)(vertex => graph.getOrElse(vertex, Set.empty))

    result shouldBe true
  }

  "GraphOperations.dijkstra" should "compute shortest distances from the start vertex" in {
    val graph = Map(
      "A" -> Set(("B", 2.0), ("C", 5.0)),
      "B" -> Set(("C", 1.0)),
      "C" -> Set.empty[(String, Double)]
    )

    val result = GraphOperations.dijkstra("A")(vertex => graph.getOrElse(vertex, Set.empty))

    result shouldBe Map(
      "A" -> 0.0,
      "B" -> 2.0,
      "C" -> 3.0
    )
  }

  it should "choose a shorter indirect path over a longer direct path" in {
    val graph = Map(
      "A" -> Set(("B", 10.0), ("C", 1.0)),
      "C" -> Set(("B", 2.0)),
      "B" -> Set.empty[(String, Double)]
    )

    val result = GraphOperations.dijkstra("A")(vertex => graph.getOrElse(vertex, Set.empty))

    result("B") shouldBe 3.0
  }

  it should "not include unreachable vertices in the result" in {
    val graph = Map(
      "A" -> Set(("B", 2.0)),
      "B" -> Set.empty[(String, Double)],
      "C" -> Set(("D", 1.0)),
      "D" -> Set.empty[(String, Double)]
    )

    val result = GraphOperations.dijkstra("A")(vertex => graph.getOrElse(vertex, Set.empty))

    result shouldBe Map(
      "A" -> 0.0,
      "B" -> 2.0
    )
  }

  it should "reject negative edge weights" in {
    val graph = Map(
      "A" -> Set(("B", -1.0)),
      "B" -> Set.empty[(String, Double)]
    )

    an[IllegalArgumentException] should be thrownBy {
      GraphOperations.dijkstra("A")(vertex => graph.getOrElse(vertex, Set.empty))
    }
  }
}
