package graphs
import zio.json._

/**
 * Représentation d'une arête pondérée.
 * * @param from   Le sommet de départ.
 * @param to     Le sommet d'arrivée.
 * @param weight Le poids (coût, distance) de la connexion.
 * @tparam V    Le type générique des sommets (ex: String, Int).
 */
case class Edge[V](from: V, to: V, weight: Double)

object Edge {
  // Génère automatiquement l'encodeur pour convertir un Edge[V] en texte JSON
  implicit def encoder[V: JsonEncoder]: JsonEncoder[Edge[V]] = DeriveJsonEncoder.gen[Edge[V]]

  // Génère automatiquement le décodeur pour reconstruire un Edge[V] depuis du texte JSON
  implicit def decoder[V: JsonDecoder]: JsonDecoder[Edge[V]] = DeriveJsonDecoder.gen[Edge[V]]
}

/**
 * L'interface (trait) globale qui définit le contrat pour tous nos types de graphes.
 * Elle utilise le type générique [V] pour s'adapter à n'importe quel type de sommet.
 */
trait Graph[V] {
  
  /**
   * Récupère tous les sommets uniques présents dans le graphe.
   * On utilise un Set pour garantir l'absence de doublons.
   */
  def vertices: Set[V]

  /**
   * Récupère toutes les arêtes uniques présentes dans le graphe.
   */
  def edges: Set[Edge[V]]

  /**
   * Récupère l'ensemble des arêtes qui partent d'un sommet spécifique.
   * * @param vertex Le sommet dont on cherche les voisins.
   */
  def neighbors(vertex: V): Set[Edge[V]]

  /**
   * Ajoute une arête au graphe.
   * Conformément à la programmation fonctionnelle, cette méthode ne modifie pas
   * le graphe actuel mais retourne une NOUVELLE instance mise à jour.
   */
  def addEdge(from: V, to: V, weight: Double): Graph[V]

  /**
   * Supprime une arête reliant un sommet 'from' à un sommet 'to'.
   * Retourne également une NOUVELLE instance de graphe.
   */
  def removeEdge(from: V, to: V): Graph[V]

  // Accès aux données du graphes pour traduire le graph en texte
  def adj: Map[V, Set[Edge[V]]]
}