package graphs

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import graphs.GraphVizExtensions._

class GraphVizSpec extends AnyFlatSpec with Matchers {

  // Test de la génération visuelle pour un graphe orienté
  "A DirectedGraph" should "generate a correct DOT string" in {
    val graph = DirectedGraph.empty[String].addEdge("Paris", "Lyon", 400.0)
    
    val expectedDot = 
      """digraph {
        |  "Paris" -> "Lyon" [label="400.0"]
        |}""".stripMargin

    graph.toDOT shouldBe expectedDot
  }

  // Test du filtrage des doublons pour un graphe non orienté (tri alphabétique L < P)
  "An UndirectedGraph" should "generate a correct DOT string without duplicate edges" in {
    val graph = UndirectedGraph.empty[String].addEdge("Paris", "Lyon", 400.0)
    
    val expectedDot = 
      """graph {
        |  "Lyon" -- "Paris" [label="400.0"]
        |}""".stripMargin

    graph.toDOT shouldBe expectedDot
  }
}