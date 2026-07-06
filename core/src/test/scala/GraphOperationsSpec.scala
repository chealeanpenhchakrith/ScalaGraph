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
}
