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

  def hasCycle[V](vertices: Set[V])(neighbors: V => Set[V]): Boolean = ???

  def dijkstra[V](start: V)(neighbors: V => Set[(V, Double)]): Map[V, Double] = ???
}
