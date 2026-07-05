package graphs
import zio.json._

/**
 * Implémentation d'un Graphe Orienté (Digraph).
 * @param adj Une Map (liste d'adjacence) qui associe chaque sommet à l'ensemble de ses arêtes sortantes.
 */

case class DirectedGraph[V](override val adj: Map[V, Set[Edge[V]]]) extends Graph[V] {
    // 1. Obtenir tous les sommets
    override def vertices: Set[V] = {
        val startVertices = adj.keySet
        val endVertices = adj.values.flatten.map(_.to).toSet
        startVertices ++ endVertices
    }

    // 2. Obtenir toutes les arêtes
    override def edges: Set[Edge[V]] = {
        adj.values.flatten.toSet
    }

    // 3. Obtenir les voisins d'un sommet donné
    override def neighbors(vertex: V): Set[Edge[V]] = {
        adj.getOrElse(vertex, Set.empty)
    }

    // 4. Ajouter une arête
    override def addEdge(from: V, to: V, weight: Double): DirectedGraph[V] = {
        val newEdge = Edge(from, to, weight)
        val existingEdges = adj.getOrElse(from, Set.empty)
        val newEdges = existingEdges + newEdge
        DirectedGraph(adj +(from -> newEdges))
    }

    // 5. Supprimer une arête
    override def removeEdge(from: V, to: V): DirectedGraph[V] = {
        val existingEdges = adj.getOrElse(from, Set.empty)
        val remainingEdges = existingEdges.filterNot(_.to == to)
        DirectedGraph(adj + (from -> remainingEdges))
    }   
}

// Objet compagnon pour initialiser facilement un graphe orienté vide
object DirectedGraph {
    def empty[V]: DirectedGraph[V] = DirectedGraph(Map.empty[V, Set[Edge[V]]])

    // Montre comment ZIO doit encoder/decoder le graphe via la Map 'adj'
    implicit def encoder[V: JsonEncoder: JsonFieldEncoder]: JsonEncoder[DirectedGraph[V]] = JsonEncoder[Map[V, Set[Edge[V]]]].contramap(_.adj)
    implicit def decoder[V: JsonDecoder: JsonFieldDecoder]: JsonDecoder[DirectedGraph[V]] = JsonDecoder[Map[V, Set[Edge[V]]]].map(DirectedGraph(_))
}