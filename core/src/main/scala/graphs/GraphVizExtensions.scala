package graphs

object GraphVizExtensions {

  // Extension pour ajouter la méthode .toDOT sur n'importe quel Graph[V]
  extension [V](graph: Graph[V]) {
    
    def toDOT: String = {
      // Configuration des mots-clés selon le type de graphe
      val isDirected = graph.isInstanceOf[DirectedGraph[V]]
      val graphType  = if (isDirected) "digraph" else "graph"
      val edgeSymbol = if (isDirected) "->" else "--"

      // On garde tout si c'est orienté, sinon on trie pour éviter les doublons
      val edgesToDisplay = if (isDirected) {
        graph.edges
      } else {
        graph.edges.filter(e => e.from.toString < e.to.toString)
      }

      // Construction du texte ligne par ligne avec foldLeft
      val edgeLines = edgesToDisplay.foldLeft("") { (accumulator, edge) =>
        accumulator + s"""  "${edge.from}" $edgeSymbol "${edge.to}" [label="${edge.weight}"]\n"""
      }

      // Assemblage au format final DOT
      s"""$graphType {
         |$edgeLines}""".stripMargin
    }
  }
}