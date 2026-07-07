package app

import graphs.*
import graphs.GraphOperations
import graphs.GraphVizExtensions.*
import zio.*
import zio.Console.*

object GraphConsoleApp extends ZIOAppDefault {

  private val initialGraph: DirectedGraph[String] =
    DirectedGraph.empty[String]
      .addEdge("Paris", "Lyon", 2.0)
      .addEdge("Paris", "Lille", 1.0)
      .addEdge("Lille", "Bruxelles", 1.5)
      .addEdge("Lyon", "Marseille", 2.5)
      .addEdge("Lyon", "Geneve", 2.0)
      .addEdge("Bruxelles", "Amsterdam", 2.0)
      .addEdge("Amsterdam", "Berlin", 6.0)
      .addEdge("Geneve", "Milan", 4.0)
      .addEdge("Milan", "Rome", 3.0)

  override def run: ZIO[Any, Throwable, Unit] =
    for {
      graphRef <- Ref.make(initialGraph)
      _ <- printWelcome
      _ <- menuLoop(graphRef)
    } yield ()

  private def printWelcome: ZIO[Any, Nothing, Unit] =
    printLine(
      """Functional Graphs - application ZIO
        |Scénario: réseau ferroviaire européen orienté
        |Les poids représentent des durées approximatives en heures.
        |""".stripMargin
    ).orDie

  private def menuLoop(graphRef: Ref[DirectedGraph[String]]): ZIO[Any, Throwable, Unit] =
    for {
      _ <- printMenu
      choice <- readInput
      continue <- handleChoice(choice, graphRef)
      _ <- ZIO.when(continue)(menuLoop(graphRef))
    } yield ()

  private def printMenu: ZIO[Any, Nothing, Unit] =
    printLine(
      """
        |1. Afficher les villes
        |2. Afficher les trajets
        |3. Afficher les voisins d'une ville
        |4. Parcours DFS depuis une ville
        |5. Parcours BFS depuis une ville
        |6. Détecter un cycle
        |7. Plus courts chemins avec Dijkstra
        |8. Ajouter un trajet
        |9. Supprimer un trajet
        |10. Exporter en GraphViz DOT
        |0. Quitter
        |Choix: """.stripMargin
    ).orDie

  private def handleChoice(choice: String, graphRef: Ref[DirectedGraph[String]]): ZIO[Any, Throwable, Boolean] =
    choice match {
      case "1" =>
        graphRef.get.flatMap(graph => printSection("Villes", graph.vertices.toList.sorted.mkString("\n"))).as(true)

      case "2" =>
        graphRef.get.flatMap(graph => printSection("Trajets", formatEdges(graph.edges))).as(true)

      case "3" =>
        for {
          graph <- graphRef.get
          city <- askCity("Ville")
          _ <- printSection(s"Voisins de $city", formatEdges(graph.neighbors(city)))
        } yield true

      case "4" =>
        for {
          graph <- graphRef.get
          city <- askCity("Ville de départ")
          result = GraphOperations.dfs(city)(neighborsOf(graph))
          _ <- printSection("DFS", result.mkString(" -> "))
        } yield true

      case "5" =>
        for {
          graph <- graphRef.get
          city <- askCity("Ville de départ")
          result = GraphOperations.bfs(city)(neighborsOf(graph))
          _ <- printSection("BFS", result.mkString(" -> "))
        } yield true

      case "6" =>
        graphRef.get
          .map(graph => GraphOperations.hasCycle(graph.vertices)(neighborsOf(graph)))
          .flatMap(hasCycle => printSection("Cycle", if (hasCycle) "Le graphe contient un cycle." else "Aucun cycle détecté."))
          .as(true)

      case "7" =>
        for {
          graph <- graphRef.get
          city <- askCity("Ville de départ")
          distances = GraphOperations.dijkstra(city)(weightedNeighborsOf(graph))
          _ <- printSection("Distances minimales", formatDistances(distances))
        } yield true

      case "8" =>
        for {
          from <- askCity("Départ")
          to <- askCity("Arrivée")
          weight <- askWeight
          _ <- graphRef.update(_.addEdge(from, to, weight))
          _ <- printLine(s"Trajet ajouté: $from -> $to ($weight h)").orDie
        } yield true

      case "9" =>
        for {
          from <- askCity("Départ")
          to <- askCity("Arrivée")
          _ <- graphRef.update(_.removeEdge(from, to))
          _ <- printLine(s"Trajet supprimé: $from -> $to").orDie
        } yield true

      case "10" =>
        graphRef.get.flatMap(graph => printSection("GraphViz DOT", graph.toDOT)).as(true)

      case "0" =>
        printLine("Fin de l'application.").orDie.as(false)

      case _ =>
        printLine("Choix invalide.").orDie.as(true)
    }

  private def readInput: ZIO[Any, Throwable, String] =
    readLine.map(_.trim).catchSome { case _: java.io.EOFException => ZIO.succeed("0") }

  private def askCity(label: String): ZIO[Any, Throwable, String] =
    print(s"$label: ").orDie *> readInput

  private def askWeight: ZIO[Any, Throwable, Double] =
    for {
      _ <- print("Durée / poids: ").orDie
      input <- readInput
      weight <- ZIO
        .attempt(input.toDouble)
        .catchAll(_ => printLine("Nombre invalide, valeur 1.0 utilisée.").orDie.as(1.0))
    } yield weight

  private def neighborsOf(graph: Graph[String])(city: String): Set[String] =
    graph.neighbors(city).map(_.to)

  private def weightedNeighborsOf(graph: Graph[String])(city: String): Set[(String, Double)] =
    graph.neighbors(city).map(edge => edge.to -> edge.weight)

  private def formatEdges(edges: Set[Edge[String]]): String =
    if (edges.isEmpty) "Aucun trajet."
    else
      edges.toList
        .sortBy(edge => (edge.from, edge.to, edge.weight))
        .map(edge => s"${edge.from} -> ${edge.to} (${edge.weight} h)")
        .mkString("\n")

  private def formatDistances(distances: Map[String, Double]): String =
    distances.toList
      .sortBy(_._2)
      .map { case (city, distance) => s"$city: $distance h" }
      .mkString("\n")

  private def printSection(title: String, content: String): ZIO[Any, Nothing, Unit] =
    printLine(s"\n--- $title ---\n$content").orDie
}