package graphs

import scala.annotation.tailrec
import scala.collection.immutable.Queue

object GraphOperations {

  def dfs[V](start: V)(neighbors: V => Set[V]): List[V] = {
    @tailrec
    def loop(stack: List[V], visited: Set[V], order: List[V]): List[V] =
      stack match {
        case Nil => order.reverse
        case vertex :: remainingStack if visited.contains(vertex) =>
          loop(remainingStack, visited, order)
        case vertex :: remainingStack =>
          val nextVertices = neighbors(vertex).filterNot(visited.contains).toList
          loop(nextVertices ++ remainingStack, visited + vertex, vertex :: order)
      }

    loop(List(start), Set.empty, List.empty)
  }

  def bfs[V](start: V)(neighbors: V => Set[V]): List[V] = {
    @tailrec
    def loop(queue: Queue[V], visited: Set[V], order: List[V]): List[V] =
      queue.dequeueOption match {
        case None => order.reverse
        case Some((vertex, remainingQueue)) if visited.contains(vertex) =>
          loop(remainingQueue, visited, order)
        case Some((vertex, remainingQueue)) =>
          val nextVertices = neighbors(vertex).filterNot(visited.contains)
          loop(remainingQueue.enqueueAll(nextVertices), visited + vertex, vertex :: order)
      }

    loop(Queue(start), Set.empty, List.empty)
  }

  def hasCycle[V](vertices: Set[V])(neighbors: V => Set[V]): Boolean = {
    @tailrec
    def loop(
        remainingRoots: List[V],
        stack: List[(V, Boolean)],
        visiting: Set[V],
        visited: Set[V]
    ): Boolean =
      stack match {
        case Nil =>
          remainingRoots.dropWhile(visited.contains) match {
            case Nil => false
            case root :: otherRoots =>
              loop(otherRoots, List((root, false)), visiting, visited)
          }
        case (vertex, true) :: remainingStack =>
          loop(remainingRoots, remainingStack, visiting - vertex, visited + vertex)
        case (vertex, false) :: _ if visiting.contains(vertex) =>
          true
        case (vertex, false) :: remainingStack if visited.contains(vertex) =>
          loop(remainingRoots, remainingStack, visiting, visited)
        case (vertex, false) :: remainingStack =>
          val nextVertices = neighbors(vertex).toList.map(next => (next, false))
          loop(
            remainingRoots,
            nextVertices ++ ((vertex, true) :: remainingStack),
            visiting + vertex,
            visited
          )
      }

    loop(vertices.toList, List.empty, Set.empty, Set.empty)
  }

  def dijkstra[V](start: V)(neighbors: V => Set[(V, Double)]): Map[V, Double] = {
    def enqueue(queue: List[(V, Double)], item: (V, Double)): List[(V, Double)] =
      (item :: queue).sortBy(_._2)

    @tailrec
    def loop(
        queue: List[(V, Double)],
        distances: Map[V, Double],
        visited: Set[V]
    ): Map[V, Double] =
      queue match {
        case Nil => distances
        case (vertex, _) :: remainingQueue if visited.contains(vertex) =>
          loop(remainingQueue, distances, visited)
        case (vertex, currentDistance) :: remainingQueue =>
          val updates = neighbors(vertex).foldLeft((remainingQueue, distances)) {
            case (_, (_, weight)) if weight < 0 =>
              throw new IllegalArgumentException("Dijkstra does not support negative edge weights")
            case ((nextQueue, nextDistances), (nextVertex, weight)) =>
              val newDistance = currentDistance + weight
              val existingDistance = nextDistances.getOrElse(nextVertex, Double.PositiveInfinity)

              if (newDistance < existingDistance)
                (enqueue(nextQueue, (nextVertex, newDistance)), nextDistances + (nextVertex -> newDistance))
              else
                (nextQueue, nextDistances)
          }

          val (updatedQueue, updatedDistances) = updates
          loop(updatedQueue, updatedDistances, visited + vertex)
      }

    loop(List((start, 0.0)), Map(start -> 0.0), Set.empty)
  }
}
