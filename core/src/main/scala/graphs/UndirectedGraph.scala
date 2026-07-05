package graphs
import zio.json._
/**
 * Implémentation d'un Graphe Non Orienté.
 * @param adj Une Map (liste d'adjacence) qui associe chaque sommet à l'ensemble de ses arêtes sortantes.
 * Chaque connexion entre deux sommets est enregistrée de manière bidirectionnelle.
 */

case class UndirectedGraph[V](override val adj: Map[V, Set[Edge[V]]]) extends Graph[V] {
    // 1. Obtenir tous les sommets
    override def vertices: Set[V] = adj.keySet

    // 2. Obtenir toutes les arêtes
    override def edges: Set[Edge[V]] = adj.values.flatten.toSet

    // 3. Obtenir les voisins d'un sommet 
    override def neighbors(vertex: V): Set[Edge[V]] = adj.getOrElse(vertex, Set.empty)

    // 4. Ajouter une arête
    override def addEdge(from: V, to: V, weight: Double): UndirectedGraph[V] = {
        // Étape 1 : On instancie les deux arêtes (l'aller et le retour)
        val go = Edge(from, to, weight)
        val back = Edge(to, from, weight)

        // Étape 2 : On récupère les arêtes de 'from' et on ajoute l'aller
        val edgesGo = adj.getOrElse(from, Set.empty) + go

        // Étape 3 : On récupère les arêtes de 'to' et on ajoute le retour
        val edgesBack = adj.getOrElse(to, Set.empty) + back

        // Étape 4 : On met à jour notre Map en y injectant les deux nouveaux ensembles
        val updatedAdj = adj + (from -> edgesGo) + (to -> edgesBack)

        // Etape 5 : On retourne une nouvelle instance de graphe non orienté avec la Map mise à jour
        UndirectedGraph(updatedAdj)
    }

    // 5. Supprimer une arête
    override def removeEdge(from: V, to: V): UndirectedGraph[V] = {
        // Étape 1 : On récupère les arêtes de 'from' et on filtre l'aller
        val edgesGo = adj.getOrElse(from, Set.empty).filterNot(_.to == to)

        // Étape 2 : On récupère les arêtes de 'to' et on filtre le retour
        val edgesBack = adj.getOrElse(to, Set.empty).filterNot(_.to == from)

        // Étape 3 : On met à jour notre Map en y injectant les deux nouveaux ensembles
        val updatedAdj = adj + (from -> edgesGo) + (to -> edgesBack)

        // Etape 4 : On retourne une nouvelle instance de graphe non orienté avec la Map mise à jour
        UndirectedGraph(updatedAdj)
    }
}

  // Objet compagnon pour initialiser facilement un graphe non orienté vide
    object UndirectedGraph {
        def empty[V]: UndirectedGraph[V] = UndirectedGraph(Map.empty[V, Set[Edge[V]]])

        // Montre comment ZIO doit encoder/decoder le graphe via la Map 'adj'
        implicit def encoder[V: JsonEncoder: JsonFieldEncoder]: JsonEncoder[UndirectedGraph[V]] = JsonEncoder[Map[V, Set[Edge[V]]]].contramap(_.adj)
        implicit def decoder[V: JsonDecoder: JsonFieldDecoder]: JsonDecoder[UndirectedGraph[V]] = JsonDecoder[Map[V, Set[Edge[V]]]].map(UndirectedGraph(_))
    }