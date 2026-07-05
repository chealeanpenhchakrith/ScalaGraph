package graphs

// On importe les classes nécessaires pour écrire nos tests unitaires avec ScalaTest
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

/**
 * La spécification de notre DirectedGraph utilisant ScalaTest.
 * AnyFunSuite permet d'écrire des blocs "test(...)".
 * Matchers permet d'écrire des vérifications super lisibles avec "shouldBe".
 */

class DirectedGraphSpec extends AnyFunSuite with Matchers {

  test("Un graphe vide ne doit avoir ni sommets ni arêtes") {
    val grapheVide = DirectedGraph.empty[String]
    
    grapheVide.vertices shouldBe Set.empty
    grapheVide.edges shouldBe Set.empty
  }

  test("Ajouter une arête doit mettre à jour les sommets, les arêtes et les voisins") {
    val g0 = DirectedGraph.empty[String]
    val g1 = g0.addEdge("Paris", "Lyon", 400.0)

    g1.vertices shouldBe Set("Paris", "Lyon")
    g1.edges shouldBe Set(Edge("Paris", "Lyon", 400.0))
    
    g1.neighbors("Paris") shouldBe Set(Edge("Paris", "Lyon", 400.0))
    g1.neighbors("Lyon") shouldBe Set.empty
  }

  test("Supprimer une arête doit correctement nettoyer le graphe") {
    val g = DirectedGraph.empty[String]
      .addEdge("Paris", "Lyon", 400.0)
      .addEdge("Paris", "Lille", 220.0)

    val gModifie = g.removeEdge("Paris", "Lyon")

    gModifie.neighbors("Paris") shouldBe Set(Edge("Paris", "Lille", 220.0))
  }
}