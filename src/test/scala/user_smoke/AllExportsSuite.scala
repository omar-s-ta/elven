package user_smoke

import elven.all.*

class AllExportsSuite extends munit.FunSuite:
  test(
    "single import elven.all.* exposes every exported type, given, factory, and extension"
  ):
    // algebra: Semigroup, Monoid, Rational Fractional given, |+|, combineAll, combineAllOption, foldMap,
    // LinearSystem ZeroTest, NonNegative + Ordering[NonNegative[T]]
    val sg: Semigroup[Int] = Semigroup.max
    assertEquals(sg.combine(2, 7), 7)
    val mon: Monoid[Int] = summon[Monoid[Int]]
    assertEquals(mon.empty, 0)
    assertEquals(Seq(Rational(1, 2), Rational(1, 3)).sum, Rational(5, 6))
    assertEquals(
      Map("a" -> 1) |+| Map("a" -> 2, "b" -> 3),
      Map("a" -> 3, "b" -> 3)
    )
    assertEquals(Vector(1, 2, 3).combineAll, 6)
    assertEquals(Vector(4, 5).combineAllOption, Some(9))
    assertEquals(Vector("x", "yy").foldMap(_.length), 3)
    val eq = LinearSystem.Equation.fixed("x", Rational(4))
    assertEquals(
      LinearSystem.solve(Seq(eq)).map(_.apply("x")),
      Some(Rational(4))
    )
    val sortedNonNeg = Seq(NonNegative(5), NonNegative(1), NonNegative(3)).sorted
    assertEquals(sortedNonNeg.map(_.value), Seq(1, 3, 5))

    // data + space: GridLike, Grid, DisjointSet, Position, Direction, Direction8, Point, Vec2, Cardinal, Compass, toVec2
    val g: Grid[Char] = Grid.parse("S.\n.#")
    val gl: GridLike[Char] = g
    val ds = DisjointSet.Ints(gl.size)
    assert(ds.union(gl.idOf(Position(0, 0)), gl.idOf(Position(0, 1))))
    assertEquals(Point(3, 4).toVec2, Vec2(3.0, 4.0))
    assertEquals(Iterate.times(Direction.Up, 2)(_.turnRight), Direction.Down)
    assertEquals(Point(0, 0) + Cardinal.Up + Compass.NE, Point(1, 2))
    assertEquals(Position(0, 0) + Direction8.DownRight, Position(1, 1))

    // graph: Adjacency, Graph, Edge.nonNeg, Neighbour.nonNeg, Search, dijkstra, aStar
    val wg = Graph.directed(Seq(Edge.nonNeg("a", "b", 5)))
    val adj: Adjacency[String, NonNegative[Int]] = wg
    assert(adj.hasEdge("a", "b"))
    val expectedFive: NonNegative[Int] = NonNegative(5)
    assertEquals(wg.dijkstra("a")("b"), expectedFive)
    assertEquals(
      wg.aStar("a", "b")(_ => NonNegative(0)).map(_.value),
      Some(5)
    )
    assertEquals(
      Search
        .dijkstra(0)(v => if v < 2 then Seq(Neighbour.nonNeg(v + 1, 3)) else Nil)(2)
        .value,
      6
    )

    // parse + runner: Parser, Day, Input (Real, Sample, Inline + year overloads)
    assertEquals(Parser.int.run("-42"), Right(-42))
    assertEquals(Input.Real(2026, "day01.txt").nonEmptyLines.size, 3)
    assertEquals(Input.Sample(2026, "sample01.txt").lines, Vector("1", "2"))
    assertEquals(Input.Inline("hello").raw, "hello")

    object SmokeDay extends Day:
      type OutputOne = Int
      type OutputTwo = Int
      def solveOne(input: Input): Int = input.lines.size
      def solveTwo(input: Input): Int = 0
    assertEquals(SmokeDay.solveOne(Input.Inline("a\nb")), 2)
end AllExportsSuite
