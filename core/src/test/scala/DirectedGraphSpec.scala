package graphs
import zio.json._
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
class DirectedGraphSpec extends AnyFlatSpec with Matchers {

  // Test du comportement initial du graphe
  "A DirectedGraph (empty)" should "have no vertices and no edges" in {
    val grapheVide = DirectedGraph.empty[String]
    
    grapheVide.vertices shouldBe Set.empty
    grapheVide.edges shouldBe Set.empty
  }

  // Test de l'ajout d'arrête et de la directivité
  "A DirectedGraph" should "properly update vertices, edges and neighbors when an edge is added" in {
    val g0 = DirectedGraph.empty[String]
    val g1 = g0.addEdge("Paris", "Lyon", 400.0)

    g1.vertices shouldBe Set("Paris", "Lyon")
    g1.edges shouldBe Set(Edge("Paris", "Lyon", 400.0))
    
    g1.neighbors("Paris") shouldBe Set(Edge("Paris", "Lyon", 400.0))
    g1.neighbors("Lyon") shouldBe Set.empty
  }

  // Test de la supression d'une arête
  it should "properly clean up the graph when an edge is removed" in {
    val g = DirectedGraph.empty[String]
      .addEdge("Paris", "Lyon", 400.0)
      .addEdge("Paris", "Lille", 220.0)

    val gModifie = g.removeEdge("Paris", "Lyon")

    gModifie.neighbors("Paris") shouldBe Set(Edge("Paris", "Lille", 220.0))
  }

  // Test de la sérialisation et désérialisation JSON avec zio-json
  "A DirectedGraph" should "be successfully serialized to JSON and deserialized back" in {
    val graph = DirectedGraph.empty[String].addEdge("Paris", "Lyon", 400.0)

    // Conversion de l'objet en json
    val jsonText = graph.toJson

    // Reconstruction du graphe à partir du json
    val decodedGraphResult = jsonText.fromJson[DirectedGraph[String]]

    // Vérifications
    decodedGraphResult.isRight shouldBe true
    
    val decodedGraph = decodedGraphResult.toOption.get
    decodedGraph.vertices shouldBe graph.vertices
    decodedGraph.edges    shouldBe graph.edges
  }
}