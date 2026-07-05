package graphs
import zio.json._

// On importe les classes nécessaires pour écrire nos tests unitaires avec ScalaTest
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

/**
 * La spécification de notre UndirectedGraph utilisant ScalaTest.
 * AnyFunSuite permet d'écrire des blocs "X should Y".
 * Matchers permet d'écrire des vérifications super lisibles avec "shouldBe".
 */

class UndirectedGraphSpec extends AnyFlatSpec with Matchers {

  "An UndirectedGraph (empty)" should "have no vertices and no edges" in {
    val grapheVide = UndirectedGraph.empty[String]
    
    grapheVide.vertices shouldBe Set.empty
    grapheVide.edges shouldBe Set.empty
  }

  "An UndirectedGraph" should "automatically create both forward and backward edges when added" in {
    val g0 = UndirectedGraph.empty[String]
    val g1 = g0.addEdge("Paris", "Lyon", 400.0)

    g1.vertices shouldBe Set("Paris", "Lyon")
    g1.edges shouldBe Set(
      Edge("Paris", "Lyon", 400.0),
      Edge("Lyon", "Paris", 400.0)
    )
    
    g1.neighbors("Paris") shouldBe Set(Edge("Paris", "Lyon", 400.0))
    g1.neighbors("Lyon") shouldBe Set(Edge("Lyon", "Paris", 400.0))
  }

  it should "remove both forward and backward edges at the same time" in {
    val g = UndirectedGraph.empty[String]
      .addEdge("Paris", "Lyon", 400.0)
      .addEdge("Paris", "Lille", 220.0)

    val gModifie = g.removeEdge("Paris", "Lyon")

    gModifie.neighbors("Paris") shouldBe Set(Edge("Paris", "Lille", 220.0))
    gModifie.neighbors("Lyon") shouldBe Set.empty
  }

  "An UndirectedGraph" should "be successfully serialized to JSON and deserialized back" in {

    val graph = UndirectedGraph.empty[String].addEdge("Paris", "Lyon", 400.0)

    // Conversion de l'objet en texte JSON
    val jsonText = graph.toJson

    // Reconstruction du graphe à partir du texte
    val decodedGraphResult = jsonText.fromJson[UndirectedGraph[String]]

    // Vérifications
    decodedGraphResult.isRight shouldBe true
    
    val decodedGraph = decodedGraphResult.toOption.get
    decodedGraph.vertices shouldBe graph.vertices
    
    decodedGraph.edges shouldBe Set(
      Edge("Paris", "Lyon", 400.0),
      Edge("Lyon", "Paris", 400.0)
    )
  }

}
