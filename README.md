# elven

A zero-dependency Scala 3 library for Advent of Code and algorithmic puzzles, published for the **JVM** and **Scala Native**.

## Motivation

Every year during Advent of Code, the same building blocks keep showing up: 2D grids, BFS and Dijkstra, union-find, small text parsers, and exact math when Part 2 rules out brute force. Instead of copying those helpers from one year's repo into the next or rewriting them per puzzle, `elven` collects them into a single library to reuse across years.

The library is a living project and under continuous improvement: new data structures, algorithms, and ergonomic refinements get added as real puzzles motivate them. Its core constraints stay the same:

- **Zero dependencies** beyond the Scala 3 standard library.
- **Immutable by default, mutable in a scope.** `Grid` and `Graph` are immutable values you can put directly into a `Set` or `Map`, with `grid.mutate` / `grid.withMutable` and `DisjointSet.Ints` backed by unboxed `Array`s when speed matters.
- **Separate types for grid cells and Cartesian points.** `Position(row, col)` + `Direction` (`row` grows down) and `Point(x, y)` / `Vec2` + `Cardinal` (`y` grows up) stay distinct so grid indexing and geometry don't mix up axes.
- **Lightweight compile-time checks where they pay off.** `NonNegative[W]` and `Parser[+A]` are `opaque type`s: literal weights in `dijkstra` / `aStar` are checked at compile time with no boxing at runtime, and parsers advance an `(input, offset)` cursor without allocating substrings on backtracking.

## Installation

<!-- x-release-please-start-version -->
For `sbt` (JVM, or Scala Native in `sbt 2.x`—use `%%%` on `sbt 1.x` Native):

```scala
libraryDependencies += "io.github.omar-s-ta" %% "elven" % "0.2.0"
```

For `scala-cli` (add `//> using platform scala-native` for Native):

```scala
//> using scala 0.2.0
//> using dep io.github.omar-s-ta::elven:0.2.0
```
<!-- x-release-please-end -->

Import everything at once when solving a puzzle:

```scala
import elven.all.*
```

Or import individual packages (`elven.space`, `elven.graph`, `elven.data`, `elven.algebra`, `elven.parse`, `elven.runner`) if you only want part of it.

## What's Included

- **`elven.space`**: `Grid` and `Grid.Mutable` (`parse`, `neighbours4`/`8`, `flood`, `regions`, `components`, rotations/flips), array coordinates (`Position`, `Direction`, `Direction8`), and Cartesian geometry (`Point`, `Vec2`, `Cardinal`, `Compass`).
- **`elven.graph`**: `Search` (`bfs`, `dfs`, `reachable`, `components`, `dijkstra`, `aStar`) over arbitrary state types, stored/implicit `Graph` (`Directed`, `Undirected`, `Implicit`, adjacency list and bitset-backed matrix), and `@tailrec` state steppers (`Iterate.times`, `fixedPoint`, `terminal`).
- **`elven.data`**: Union-find via `DisjointSet.Ints` (dense `0 until n` ids, pairable with `grid.idOf(pos)`) and `DisjointSet.Mutable[T]` for arbitrary types.
- **`elven.algebra`**: `Semigroup` and `Monoid` (`|+|`, `combineAll`, `foldMap`), exact `BigInt`-backed `Rational` with a `Fractional` instance, `NonNegative`, and `LinearSystem` (Gauss-Jordan over `Double` or `Rational`, including underdetermined systems).
- **`elven.parse`**: Backtracking `Parser` combinators (`int`, `long`, `word`, `string`, `regex`, `sep1`, `foldLeft`, etc.) with furthest-offset `line.col` caret errors.
- **`elven.runner`**: `Day` trait with per-part timing and `Input` (`Real`, `Sample`, `Inline`, plus `(year, name)` helpers for multi-year resource folders).

Full API reference: **[omar-s-ta.github.io/elven](https://omar-s-ta.github.io/elven/)**.

## Quick Tour

### Grids and local mutation

```scala
import elven.all.*

val grid = Grid.parse(rawText)
val start = grid.find(_ == 'S').get

// Repeatedly fill in dead-end corridors; each step mutates an unboxed Array[Char]
// copy and freezes back to an immutable Grid[Char].
val pruned = Iterate.fixedPoint(grid): g =>
  g.mutate: m =>
    for p <- g.findAll(_ == '.') if g.neighbours4(p).count(g(_) != '#') <= 1 do
      m(p) = '#'
```

### Shortest paths over custom state

`Search` runs directly on a transition function, so you don't have to materialize a `Graph` first:

```scala
final case class State(pos: Position, dir: Direction)

val dists = Search.dijkstra(State(start, Direction.Right)):
  case State(pos, dir) =>
    val turns = Seq(
      Neighbour.nonNeg(State(pos, dir.turnLeft), 1000),
      Neighbour.nonNeg(State(pos, dir.turnRight), 1000)
    )
    val next = pos + dir
    if grid.getOrElse(next, '#') != '#' then
      turns :+ Neighbour.nonNeg(State(next, dir), 1)
    else turns
```

### Exact linear systems and monoids

`LinearSystem.solve` handles exact `Rational` arithmetic and still reports every uniquely determined variable even if other variables in the system are underconstrained:

```scala
import LinearSystem.Equation

val eqs = Seq(
  Equation.fixed("a", Rational(10)),
  Equation.equalsZero("mid" -> Rational(2), "a" -> Rational(-1), "b" -> Rational(-1)),
  Equation.fixed("b", Rational(24)),
  Equation.equalsZero("x" -> Rational(1), "y" -> Rational(-1)) // free pair
)

val sol = LinearSystem.solve(eqs).get
sol("mid")        // Rational(17)
sol.undetermined  // Set("x", "y")

// Single-pass aggregation via Tuple + Map Monoids:
val (lineCount, charCount, byFirstChar) =
  lines.foldMap(s => (1, s.length, Map(s.head -> 1)))
```

### Parser combinators

```scala
import Parser.*

val vec3: Parser[(Long, Long, Long)] =
  ((long <* string(", ")) ** (long <* string(", ")) ** long).map:
    case ((x, y), z) => (x, y, z)

val hailstone = (vec3 <* string(" @ ")) ** vec3
hailstone.unsafeRun("19, 13, 30 @ -2, 1, -2")
```

Failures point to the furthest offset reached:

```text
1.9 expected long
19, 13, oops @ -2, 1, -2
        ^
```

### Day runner

```scala
package y2026

import elven.all.*

object Day01 extends Day:
  type OutputOne = Long
  type OutputTwo = Long

  def solveOne(input: Input): Long =
    val scale = input.pick(sample = 10L, real = 1_000_000L)
    input.nonEmptyLines.size * scale

  def solveTwo(input: Input): Long = 0L

  @main def run2026Day01: Unit = run(2026, "day01.txt") // reads resources/2026/day01.txt
```

## Building Locally

Requires `sbt 2.1.4+`:

```bash
sbt test          # run test suite
sbt doc           # generate Scaladoc
sbt publishLocal  # publish to local Ivy cache
```

## License

Apache License 2.0. See [LICENSE](LICENSE).
